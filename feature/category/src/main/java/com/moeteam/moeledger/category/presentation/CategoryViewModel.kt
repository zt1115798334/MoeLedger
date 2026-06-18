package com.moeteam.moeledger.category.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.category.domain.model.*
import com.moeteam.moeledger.category.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val getAllCategories: GetAllCategoriesUseCase,
    private val getCategoryTree: GetCategoryTreeUseCase,
    private val createCategory: CreateCategoryUseCase,
    private val updateCategory: UpdateCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val updateCategorySortOrder: UpdateCategorySortOrderUseCase,
    private val updateCategoryIcon: UpdateCategoryIconUseCase,
    private val updateCategoryColor: UpdateCategoryColorUseCase,
    private val updateCategoryVisibility: UpdateCategoryVisibilityUseCase,
    private val incrementCategoryUsage: IncrementCategoryUsageUseCase,
    private val getAllIcons: GetAllIconsUseCase,
    private val searchIcons: SearchIconsUseCase,
    private val getIconsByCategory: GetIconsByCategoryUseCase,
    private val getPopularIcons: GetPopularIconsUseCase,
    private val getRecentlyUsedIcons: GetRecentlyUsedIconsUseCase,
    private val getFavoriteIcons: GetFavoriteIconsUseCase,
    private val toggleFavoriteIcon: ToggleFavoriteIconUseCase,
    private val getPopularCategories: GetPopularCategoriesUseCase,
    private val initializeDefaultCategories: InitializeDefaultCategoriesUseCase,
    private val dispatchers: MoeDispatcher
) : ViewModel() {

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(CategoryMainUiState())
    val mainUiState: StateFlow<CategoryMainUiState> = _mainUiState.asStateFlow()

    private val _listUiState = MutableStateFlow(CategoryListUiState())
    val listUiState: StateFlow<CategoryListUiState> = _listUiState.asStateFlow()

    private val _editUiState = MutableStateFlow(CategoryEditUiState())
    val editUiState: StateFlow<CategoryEditUiState> = _editUiState.asStateFlow()

    private val _iconPickerUiState = MutableStateFlow(IconPickerUiState())
    val iconPickerUiState: StateFlow<IconPickerUiState> = _iconPickerUiState.asStateFlow()

    private val _colorPickerUiState = MutableStateFlow(ColorPickerUiState())
    val colorPickerUiState: StateFlow<ColorPickerUiState> = _colorPickerUiState.asStateFlow()

    private val _popularUiState = MutableStateFlow(PopularCategoriesUiState())
    val popularUiState: StateFlow<PopularCategoriesUiState> = _popularUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<CategoryEvent>()
    val events: SharedFlow<CategoryEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        initializeDefaultCategories()
        loadCategories()
        loadIcons()
        loadPopularCategories()
    }

    private fun initializeDefaultCategories() {
        viewModelScope.launch(dispatchers.io) {
            initializeDefaultCategories()
        }
    }

    // ==========================================
    // 主界面操作
    // ==========================================
    
    fun onMainEvent(event: CategoryMainEvent) {
        when (event) {
            is CategoryMainEvent.SelectTab -> {
                _mainUiState.update { it.copy(selectedTab = event.tab) }
                loadCategories()
            }
            is CategoryMainEvent.Refresh -> loadCategories()
        }
    }

    // ==========================================
    // 分类列表操作
    // ==========================================
    
    private fun loadCategories() {
        viewModelScope.launch(dispatchers.io) {
            val type = when (_mainUiState.value.selectedTab) {
                CategoryTab.INCOME -> CategoryType.INCOME
                CategoryTab.EXPENSE -> CategoryType.EXPENSE
                CategoryTab.TRANSFER -> CategoryType.TRANSFER
            }
            
            _listUiState.update { it.copy(isLoading = true) }
            
            getAllCategories(type).catch { e ->
                _listUiState.update { it.copy(isLoading = false, error = e.message) }
            }.onEach { categories ->
                val groups = categories.groupBy { if (it.parentId == null) "main" else "sub" }
                    .map { CategoryGroup(
                        type = type,
                        categories = it.value
                    ) }
                
                _listUiState.update { state ->
                    state.copy(
                        isLoading = false,
                        categories = categories,
                        groups = groups
                    )
                }
            }.launchIn(viewModelScope)
        }
    }

    fun onListEvent(event: CategoryListEvent) {
        when (event) {
            is CategoryListEvent.AddCategory -> _events.emit(CategoryEvent.NavigateToAdd)
            is CategoryListEvent.EditCategory -> _events.emit(CategoryEvent.NavigateToEdit(event.categoryId))
            is CategoryListEvent.DeleteCategory -> deleteCategoryRecord(event.categoryId)
            is CategoryListEvent.ToggleVisibility -> toggleVisibility(event.categoryId, event.isHidden)
        }
    }

    private fun deleteCategoryRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteCategory(id)) {
                is MoeResult.Success -> {
                    _events.emit(CategoryEvent.ShowToast("删除成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(CategoryEvent.ShowError(result.message))
                }
            }
        }
    }

    private fun toggleVisibility(id: String, isHidden: Boolean) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = updateCategoryVisibility(id, isHidden)) {
                is MoeResult.Success -> {
                    _events.emit(CategoryEvent.ShowToast(
                        if (isHidden) "已隐藏" else "已显示"
                    ))
                }
                is MoeResult.Error -> {
                    _events.emit(CategoryEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 分类编辑操作
    // ==========================================
    
    fun onEditEvent(event: CategoryEditEvent) {
        when (event) {
            is CategoryEditEvent.SetName -> {
                _editUiState.update { it.copy(name = event.name, nameError = null) }
            }
            is CategoryEditEvent.SetType -> {
                _editUiState.update { it.copy(type = event.type) }
            }
            is CategoryEditEvent.SetIcon -> {
                _editUiState.update { it.copy(selectedIcon = event.icon) }
            }
            is CategoryEditEvent.SetColor -> {
                _editUiState.update { it.copy(selectedColor = event.color) }
            }
            is CategoryEditEvent.SetParent -> {
                _editUiState.update { it.copy(parentId = event.parentId) }
            }
            is CategoryEditEvent.SetHidden -> {
                _editUiState.update { it.copy(isHidden = event.isHidden) }
            }
            is CategoryEditEvent.Save -> saveCategory()
            is CategoryEditEvent.Cancel -> {
                _editUiState.value = CategoryEditUiState()
                _events.emit(CategoryEvent.NavigateBack)
            }
        }
    }

    private fun saveCategory() {
        val state = _editUiState.value
        
        if (state.name.isBlank()) {
            _editUiState.update { it.copy(nameError = "分类名称不能为空") }
            return
        }
        
        viewModelScope.launch(dispatchers.io) {
            _editUiState.update { it.copy(isLoading = true) }
            
            val category = Category(
                id = state.editingCategoryId ?: UUID.randomUUID().toString(),
                name = state.name,
                type = state.type,
                iconId = state.selectedIcon?.id ?: "other_help",
                iconName = state.selectedIcon?.name ?: "help",
                iconType = state.selectedIcon?.type ?: IconType.MATERIAL,
                color = state.selectedColor,
                parentId = state.parentId,
                isHidden = state.isHidden
            )
            
            val result = if (state.isEditing) {
                updateCategory(category)
            } else {
                createCategory(category).map { it }
            }
            
            _editUiState.update { it.copy(isLoading = false) }
            
            when (result) {
                is MoeResult.Success -> {
                    _events.emit(CategoryEvent.ShowToast(
                        if (state.isEditing) "更新成功" else "创建成功"
                    ))
                    _editUiState.value = CategoryEditUiState()
                    _events.emit(CategoryEvent.NavigateBack)
                    loadCategories()
                }
                is MoeResult.Error -> {
                    _editUiState.update { it.copy(error = result.message) }
                    _events.emit(CategoryEvent.ShowError(result.message))
                }
            }
        }
    }

    fun loadCategoryForEdit(categoryId: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getCategoryById(categoryId)) {
                is MoeResult.Success -> {
                    val category = result.data
                    _editUiState.update { state ->
                        state.copy(
                            isEditing = true,
                            editingCategoryId = category.id,
                            name = category.name,
                            type = category.type,
                            selectedIcon = Icon(
                                id = category.iconId,
                                name = category.iconName,
                                displayName = category.iconName,
                                type = category.iconType,
                                value = category.iconName,
                                category = IconCategory.OTHER
                            ),
                            selectedColor = category.color,
                            parentId = category.parentId,
                            isHidden = category.isHidden
                        )
                    }
                }
                is MoeResult.Error -> {
                    _events.emit(CategoryEvent.ShowError(result.message))
                }
            }
        }
    }

    private suspend fun getCategoryById(id: String): MoeResult<Category> {
        return try {
            // TODO: 实现获取分类
            MoeResult.Error("未实现")
        } catch (e: Exception) {
            MoeResult.Error(e.message ?: "获取分类失败")
        }
    }

    // ==========================================
    // 图标选择操作
    // ==========================================
    
    fun loadIcons() {
        viewModelScope.launch(dispatchers.io) {
            val icons = getAllIcons()
            val favorites = getFavoriteIcons()
            val recentlyUsed = getRecentlyUsedIcons()
            val popular = getPopularIcons()
            
            _iconPickerUiState.update { state ->
                state.copy(
                    icons = icons,
                    filteredIcons = icons,
                    favorites = favorites,
                    recentlyUsed = recentlyUsed,
                    popularIcons = popular
                )
            }
        }
    }

    fun onIconPickerEvent(event: IconPickerEvent) {
        when (event) {
            is IconPickerEvent.Search -> searchIconsByName(event.query)
            is IconPickerEvent.SelectCategory -> filterIconsByCategory(event.category)
            is IconPickerEvent.SelectIcon -> selectIcon(event.icon)
            is IconPickerEvent.ToggleFavorite -> toggleIconFavorite(event.iconId)
            is IconPickerEvent.ShowFavorites -> showFavoritesOnly()
            is IconPickerEvent.ShowAll -> showAllIcons()
            is IconPickerEvent.Dismiss -> {
                _iconPickerUiState.update { it.copy(selectedIcon = null) }
                _events.emit(CategoryEvent.NavigateBack)
            }
        }
    }

    private fun searchIconsByName(query: String) {
        _iconPickerUiState.update { it.copy(searchQuery = query) }
        
        val filteredIcons = if (query.isBlank()) {
            getAllIcons()
        } else {
            searchIcons(query)
        }
        
        _iconPickerUiState.update { it.copy(filteredIcons = filteredIcons) }
    }

    private fun filterIconsByCategory(category: IconCategory?) {
        _iconPickerUiState.update { it.copy(selectedCategory = category) }
        
        val filteredIcons = if (category == null) {
            getAllIcons()
        } else {
            getIconsByCategory(category)
        }
        
        _iconPickerUiState.update { it.copy(filteredIcons = filteredIcons) }
    }

    private fun selectIcon(icon: Icon) {
        _iconPickerUiState.update { it.copy(selectedIcon = icon) }
        _editUiState.update { it.copy(selectedIcon = icon) }
        _events.emit(CategoryEvent.NavigateBack)
    }

    private fun toggleIconFavorite(iconId: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = toggleFavoriteIcon(iconId)) {
                is MoeResult.Success -> {
                    loadIcons()
                }
                is MoeResult.Error -> {
                    _events.emit(CategoryEvent.ShowError(result.message))
                }
            }
        }
    }

    private fun showFavoritesOnly() {
        _iconPickerUiState.update { state ->
            state.copy(
                showFavoritesOnly = true,
                filteredIcons = state.favorites
            )
        }
    }

    private fun showAllIcons() {
        _iconPickerUiState.update { state ->
            state.copy(
                showFavoritesOnly = false,
                filteredIcons = state.icons
            )
        }
    }

    // ==========================================
    // 颜色选择操作
    // ==========================================
    
    fun onColorPickerEvent(event: ColorPickerEvent) {
        when (event) {
            is ColorPickerEvent.SelectColor -> {
                _colorPickerUiState.update { it.copy(selectedColor = event.color) }
                _editUiState.update { it.copy(selectedColor = event.color) }
                _events.emit(CategoryEvent.NavigateBack)
            }
            is ColorPickerEvent.Dismiss -> {
                _colorPickerUiState.update { it.copy(showColorPicker = false) }
                _events.emit(CategoryEvent.NavigateBack)
            }
        }
    }

    // ==========================================
    // 热门分类操作
    // ==========================================
    
    private fun loadPopularCategories() {
        viewModelScope.launch(dispatchers.io) {
            _popularUiState.update { it.copy(isLoading = true) }
            
            getPopularCategories().catch { e ->
                _popularUiState.update { it.copy(isLoading = false, error = e.message) }
            }.onEach { categories ->
                _popularUiState.update { state ->
                    state.copy(isLoading = false, categories = categories)
                }
            }.launchIn(viewModelScope)
        }
    }

    // ==========================================
    // 排序操作
    // ==========================================
    
    fun moveCategory(fromIndex: Int, toIndex: Int) {
        val currentCategories = _listUiState.value.categories.toMutableList()
        if (fromIndex < 0 || fromIndex >= currentCategories.size ||
            toIndex < 0 || toIndex >= currentCategories.size) {
            return
        }
        
        val item = currentCategories.removeAt(fromIndex)
        currentCategories.add(toIndex, item)
        
        // 更新排序
        viewModelScope.launch(dispatchers.io) {
            currentCategories.forEachIndexed { index, category ->
                updateCategorySortOrder(category.id, index)
            }
        }
        
        _listUiState.update { it.copy(categories = currentCategories) }
    }
}

// ==========================================
// 事件定义
// ==========================================

sealed interface CategoryMainEvent {
    data class SelectTab(val tab: CategoryTab) : CategoryMainEvent
    data object Refresh : CategoryMainEvent
}

sealed interface CategoryListEvent {
    data object AddCategory : CategoryListEvent
    data class EditCategory(val categoryId: String) : CategoryListEvent
    data class DeleteCategory(val categoryId: String) : CategoryListEvent
    data class ToggleVisibility(val categoryId: String, val isHidden: Boolean) : CategoryListEvent
}

sealed interface CategoryEditEvent {
    data class SetName(val name: String) : CategoryEditEvent
    data class SetType(val type: CategoryType) : CategoryEditEvent
    data class SetIcon(val icon: Icon) : CategoryEditEvent
    data class SetColor(val color: String) : CategoryEditEvent
    data class SetParent(val parentId: String?) : CategoryEditEvent
    data class SetHidden(val isHidden: Boolean) : CategoryEditEvent
    data object Save : CategoryEditEvent
    data object Cancel : CategoryEditEvent
}

sealed interface IconPickerEvent {
    data class Search(val query: String) : IconPickerEvent
    data class SelectCategory(val category: IconCategory?) : IconPickerEvent
    data class SelectIcon(val icon: Icon) : IconPickerEvent
    data class ToggleFavorite(val iconId: String) : IconPickerEvent
    data object ShowFavorites : IconPickerEvent
    data object ShowAll : IconPickerEvent
    data object Dismiss : IconPickerEvent
}

sealed interface ColorPickerEvent {
    data class SelectColor(val color: String) : ColorPickerEvent
    data object Dismiss : ColorPickerEvent
}
