package com.moeteam.moeledger.category.domain.model

import java.time.Instant

// ==========================================
// 分类类型
// ==========================================

enum class CategoryType {
    INCOME,     // 收入
    EXPENSE,    // 支出
    TRANSFER    // 转账
}

// ==========================================
// 分类
// ==========================================

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val iconId: String,
    val iconName: String,
    val iconType: IconType,
    val color: String,
    val parentId: String? = null,
    val subCategories: List<Category> = emptyList(),
    val sortOrder: Int = 0,
    val isDefault: Boolean = false,
    val isHidden: Boolean = false,
    val usageCount: Int = 0,
    val lastUsedAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

// ==========================================
// 图标类型
// ==========================================

enum class IconType {
    MATERIAL,   // Material Design 图标
    EMOJI,      // Emoji 表情
    CUSTOM      // 自定义图标
}

// ==========================================
// 图标
// ==========================================

data class Icon(
    val id: String,
    val name: String,
    val displayName: String,
    val type: IconType,
    val value: String,          // Material图标名、Emoji字符、或自定义路径
    val category: IconCategory,
    val tags: List<String> = emptyList(),
    val isSystem: Boolean = true,
    val isFavorite: Boolean = false,
    val usageCount: Int = 0
)

// ==========================================
// 图标分类
// ==========================================

enum class IconCategory {
    FOOD,           // 餐饮
    TRANSPORT,      // 交通
    SHOPPING,       // 购物
    HOUSING,        // 住房
    ENTERTAINMENT,  // 娱乐
    EDUCATION,      // 教育
    MEDICAL,        // 医疗
    PET,            // 宠物
    TRAVEL,         // 旅行
    INCOME,         // 收入
    INVESTMENT,     // 投资
    BILL,           // 账单
    MONEY,          // 金钱
    DIGITAL,        // 数码
    LIFESTYLE,      // 生活
    SOCIAL,         // 社交
    HEALTH,         // 健康
    OTHER           // 其他
}

// ==========================================
// 图标搜索结果
// ==========================================

data class IconSearchResult(
    val icons: List<Icon>,
    val totalCount: Int,
    val query: String
)

// ==========================================
// 热门分类
// ==========================================

data class PopularCategory(
    val name: String,
    val iconId: String,
    val iconName: String,
    val color: String,
    val type: CategoryType,
    val usageCount: Int,
    val isPopular: Boolean = true
)

// ==========================================
// 分类统计
// ==========================================

data class CategoryUsageStats(
    val categoryId: String,
    val categoryName: String,
    val usageCount: Int,
    val lastUsedAt: Instant?,
    val totalAmount: Double = 0.0
)

// ==========================================
// 分类颜色
// ==========================================

data class CategoryColor(
    val name: String,
    val hex: String,
    val isPopular: Boolean = false
)

// ==========================================
// 分类组
// ==========================================

data class CategoryGroup(
    val type: CategoryType,
    val categories: List<Category>
)

// ==========================================
// 分类树
// ==========================================

data class CategoryTree(
    val root: List<Category>,
    val flatMap: Map<String, Category>
)
