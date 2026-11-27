package com.denzelchiu.expense_tracker.feature.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelchiu.expense_tracker.data.repository.CategoryRepository
import com.denzelchiu.expense_tracker.domain.model.Category
import com.denzelchiu.expense_tracker.domain.model.CategoryType
import com.denzelchiu.expense_tracker.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryEditorUiState(
    val loading: Boolean = true,
    val isEditing: Boolean = false,
    /** The category being edited, or 0 for a new one. */
    val id: Long = 0,
    val type: CategoryType = CategoryType.EXPENSE,
    /** Set when this is, or will be, a subcategory. */
    val parent: Category? = null,
    val name: String = "",
    val iconKey: String = DEFAULT_ICON,
    val archived: Boolean = false,
    /** Active subcategories, shown when editing a top-level category. */
    val children: List<Category> = emptyList(),
    val canRemove: Boolean = true,
    val inUse: Boolean = false,
    val nameError: Boolean = false,
    val done: Boolean = false,
) {
    val isFees: Boolean get() = !canRemove
}

private const val DEFAULT_ICON = "other"

@HiltViewModel
class CategoryEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CategoryRepository,
) : ViewModel() {

    private val editId: Long = savedStateHandle.get<Long>(NavArgs.CATEGORY_ID) ?: -1L
    private val initialType: CategoryType = savedStateHandle.get<String>(NavArgs.CATEGORY_TYPE)
        ?.let { name -> CategoryType.entries.firstOrNull { it.name == name } } ?: CategoryType.EXPENSE
    private val parentId: Long = savedStateHandle.get<Long>(NavArgs.PARENT_ID) ?: -1L

    private val _state = MutableStateFlow(CategoryEditorUiState())
    val state: StateFlow<CategoryEditorUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
        if (editId > 0) {
            // Subcategories can be added from this screen, so keep the list current when coming back.
            viewModelScope.launch {
                repository.observeAll().collect { all ->
                    _state.update { it.copy(children = all.filter { c -> c.parentId == editId && !c.archived }) }
                }
            }
        }
    }

    private suspend fun load() {
        val all = repository.observeAll().first()
        val byId = all.associateBy { it.id }
        val existing = byId[editId]
        if (existing != null) {
            _state.update {
                it.copy(
                    loading = false,
                    isEditing = true,
                    id = existing.id,
                    type = existing.type,
                    parent = existing.parentId?.let(byId::get),
                    name = existing.name,
                    iconKey = existing.iconKey,
                    archived = existing.archived,
                    children = all.filter { c -> c.parentId == existing.id && !c.archived },
                    canRemove = repository.canRemove(existing.id),
                    inUse = repository.isInUse(existing.id),
                )
            }
            return
        }
        val parent = byId[parentId]
        _state.update {
            it.copy(loading = false, type = parent?.type ?: initialType, parent = parent)
        }
    }

    fun setName(value: String) = _state.update { it.copy(name = value, nameError = false) }

    fun setIcon(key: String) = _state.update { it.copy(iconKey = key) }

    fun save() {
        val s = _state.value
        if (s.loading) return
        if (s.name.isBlank()) {
            _state.update { it.copy(nameError = true) }
            return
        }
        viewModelScope.launch {
            repository.save(
                Category(
                    id = if (s.isEditing) editId else 0,
                    name = s.name,
                    type = s.type,
                    iconKey = s.iconKey,
                    parentId = s.parent?.id,
                ),
            )
            _state.update { it.copy(done = true) }
        }
    }

    fun remove() {
        if (!_state.value.isEditing) return
        viewModelScope.launch {
            repository.remove(editId)
            _state.update { it.copy(done = true) }
        }
    }

    fun restore() {
        if (!_state.value.isEditing) return
        viewModelScope.launch {
            repository.restore(editId)
            _state.update { it.copy(done = true) }
        }
    }
}
