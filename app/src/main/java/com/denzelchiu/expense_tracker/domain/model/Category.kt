package com.denzelchiu.expense_tracker.domain.model

enum class CategoryType { EXPENSE, INCOME }

/**
 * An income or expense category. [parentId] is set on subcategories, which sit exactly one level
 * below a top-level category of the same type.
 */
data class Category(
    val id: Long = 0,
    val name: String,
    val type: CategoryType,
    /** Key into the app's icon set, see ui/components/CategoryIcons.kt. */
    val iconKey: String,
    val parentId: Long? = null,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
) {
    val isSubcategory: Boolean get() = parentId != null
}

/** A planned amount for one top-level expense category in one month, in RWF minor units. */
data class Budget(
    val categoryId: Long,
    val planned: Long,
)
