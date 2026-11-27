package com.denzelchiu.expense_tracker.data.repository

import com.denzelchiu.expense_tracker.data.db.CategoryDao
import com.denzelchiu.expense_tracker.data.db.CategoryEntity
import com.denzelchiu.expense_tracker.data.db.DefaultCategories
import com.denzelchiu.expense_tracker.data.db.toDomain
import com.denzelchiu.expense_tracker.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

enum class RemoveResult { DELETED, ARCHIVED }

@Singleton
class CategoryRepository @Inject constructor(
    private val dao: CategoryDao,
    private val clock: Clock,
) {
    /** Every category including archived ones, so old transactions can still show their category. */
    fun observeAll(): Flow<List<Category>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun get(id: Long): Category? = dao.get(id)?.toDomain()

    /** Inserts when [Category.id] is 0 and returns the ID. */
    suspend fun save(category: Category): Long {
        val name = category.name.trim()
        require(name.isNotEmpty()) { "Category name is empty" }
        if (category.id == 0L) {
            val parent = category.parentId?.let { dao.get(it) }
            require(category.parentId == null || (parent != null && parent.parentId == null && parent.type == category.type)) {
                "A subcategory needs a top-level parent of the same type"
            }
            val order = dao.nextSortOrder(category.type.name, category.parentId)
            return dao.insert(
                CategoryEntity(
                    name = name,
                    type = category.type,
                    iconKey = category.iconKey,
                    parentId = category.parentId,
                    sortOrder = order,
                    archived = false,
                    createdAt = clock.millis(),
                ),
            )
        }
        val existing = requireNotNull(dao.get(category.id)) { "Category ${category.id} not found" }
        dao.update(existing.copy(name = name, iconKey = category.iconKey))
        return category.id
    }

    suspend fun isInUse(id: Long): Boolean =
        dao.countTransactions(id) > 0 || dao.countChildren(id) > 0 || dao.countBudgets(id) > 0

    /**
     * Brings an archived category back. A top-level category brings its subcategories back too,
     * since archiving it archived them; a subcategory brings its parent back so it can be reached.
     */
    suspend fun restore(id: Long) {
        val category = dao.get(id) ?: return
        dao.update(category.copy(archived = false))
        if (category.parentId == null) dao.unarchiveChildren(category.id)
        category.parentId?.let { parentId ->
            dao.get(parentId)?.takeIf { it.archived }?.let { dao.update(it.copy(archived = false)) }
        }
    }

    /** Fees is the home of transfer fees and is never removed. */
    fun canRemove(id: Long): Boolean = id != DefaultCategories.FEES_ID

    /**
     * Deletes a category that nothing refers to. One that has transactions, budgets or
     * subcategories is archived instead, which hides it from pickers but keeps history intact.
     */
    suspend fun remove(id: Long): RemoveResult {
        require(canRemove(id)) { "This category can't be removed" }
        return if (isInUse(id)) {
            dao.archiveWithChildren(id)
            RemoveResult.ARCHIVED
        } else {
            dao.deleteById(id)
            RemoveResult.DELETED
        }
    }
}
