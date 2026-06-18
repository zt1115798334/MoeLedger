package com.moeteam.moeledger.category.presentation

import com.moeteam.moeledger.category.domain.model.*

// ==========================================
// 主界面 UiState
// ==========================================

data class CategoryMainUiState(
    val selectedTab: CategoryTab = CategoryTab.EXPENSE,
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class CategoryTab {
    INCOME,
    EXPENSE,
    TRANSFER
}

// ==========================================
// 分类列表 UiState
// ==========================================

data class CategoryListUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val groups: List<CategoryGroup> = emptyList(),
    val error: String? = null
)

// ==========================================
// 分类编辑 UiState
// ==========================================

data class CategoryEditUiState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val editingCategoryId: String? = null,
    val name: String = "",
    val nameError: String? = null,
    val type: CategoryType = CategoryType.EXPENSE,
    val selectedIcon: Icon? = null,
    val selectedColor: String = "#FF85A2",
    val parentId: String? = null,
    val isHidden: Boolean = false,
    val error: String? = null
)

// ==========================================
// 图标选择 UiState
// ==========================================

data class IconPickerUiState(
    val isLoading: Boolean = false,
    val icons: List<Icon> = emptyList(),
    val filteredIcons: List<Icon> = emptyList(),
    val selectedIcon: Icon? = null,
    val searchQuery: String = "",
    val selectedCategory: IconCategory? = null,
    val showFavoritesOnly: Boolean = false,
    val favorites: List<Icon> = emptyList(),
    val recentlyUsed: List<Icon> = emptyList(),
    val popularIcons: List<Icon> = emptyList(),
    val error: String? = null
)

// ==========================================
// 颜色选择 UiState
// ==========================================

data class ColorPickerUiState(
    val selectedColor: String = "#FF85A2",
    val showColorPicker: Boolean = false,
    val presetColors: List<CategoryColor> = presetColors
)

val presetColors = listOf(
    CategoryColor("粉红", "#FF85A2", true),
    CategoryColor("红色", "#F44336", true),
    CategoryColor("橙色", "#FF9800", true),
    CategoryColor("黄色", "#FFEB3B", true),
    CategoryColor("绿色", "#4CAF50", true),
    CategoryColor("青色", "#00BCD4", true),
    CategoryColor("蓝色", "#2196F3", true),
    CategoryColor("紫色", "#9C27B0", true),
    CategoryColor("棕色", "#795548", true),
    CategoryColor("灰色", "#9E9E9E", true),
    CategoryColor("珊瑚色", "#FF7043", false),
    CategoryColor("玫瑰色", "#E91E63", false),
    CategoryColor("靛色", "#3F51B5", false),
    CategoryColor("青柠色", "#CDDC39", false),
    CategoryColor("桃色", "#FFC107", false),
    CategoryColor("薄荷色", "#26A69A", false),
    CategoryColor("薰衣草色", "#7E57C2", false),
    CategoryColor("腮红色", "#EF9A9A", false),
    CategoryColor("天蓝色", "#81D4FA", false),
    CategoryColor("浅绿色", "#A5D6A7", false)
)

// ==========================================
// 热门分类 UiState
// ==========================================

data class PopularCategoriesUiState(
    val isLoading: Boolean = false,
    val categories: List<PopularCategory> = emptyList(),
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface CategoryEvent {
    // 导航
    data object NavigateBack : CategoryEvent
    data object NavigateToAdd : CategoryEvent
    data class NavigateToEdit(val categoryId: String) : CategoryEvent
    data object NavigateToIconPicker : CategoryEvent
    data object NavigateToColorPicker : CategoryEvent
    
    // 操作
    data class ShowToast(val message: String) : CategoryEvent
    data class ShowError(val message: String) : CategoryEvent
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : CategoryEvent
}
