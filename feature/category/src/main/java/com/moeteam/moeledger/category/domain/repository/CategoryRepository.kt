package com.moeteam.moeledger.category.domain.repository

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.category.domain.model.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// Repository Interface
// ==========================================

interface CategoryRepository {

    // ==========================================
    // 分类查询
    // ==========================================
    
    fun getAllCategories(): Flow<List<Category>>
    
    fun getCategoriesByType(type: CategoryType): Flow<List<Category>>
    
    fun getTopLevelCategories(type: CategoryType): Flow<List<Category>>
    
    fun getSubCategories(parentId: String): Flow<List<Category>>
    
    fun searchCategories(query: String): Flow<List<Category>>
    
    fun getVisibleCategories(): Flow<List<Category>>
    
    suspend fun getCategoryById(id: String): MoeResult<Category>
    
    suspend fun getCategoryTree(type: CategoryType): MoeResult<CategoryTree>

    // ==========================================
    // 分类操作
    // ==========================================
    
    suspend fun createCategory(category: Category): MoeResult<String>
    
    suspend fun updateCategory(category: Category): MoeResult<Unit>
    
    suspend fun deleteCategory(id: String): MoeResult<Unit>
    
    suspend fun updateCategorySortOrder(id: String, sortOrder: Int): MoeResult<Unit>
    
    suspend fun updateCategoryIcon(id: String, iconId: String, iconName: String, iconType: String): MoeResult<Unit>
    
    suspend fun updateCategoryColor(id: String, color: String): MoeResult<Unit>
    
    suspend fun updateCategoryVisibility(id: String, isHidden: Boolean): MoeResult<Unit>
    
    suspend fun incrementCategoryUsage(id: String): MoeResult<Unit>

    // ==========================================
    // 图标操作
    // ==========================================
    
    fun getAllIcons(): List<Icon>
    
    fun searchIcons(query: String): List<Icon>
    
    fun getIconsByCategory(category: IconCategory): List<Icon>
    
    fun getPopularIcons(limit: Int = 20): List<Icon>
    
    fun getRecentlyUsedIcons(limit: Int = 10): List<Icon>

    // ==========================================
    // 图标收藏
    // ==========================================
    
    fun getFavoriteIcons(): Flow<List<Icon>>
    
    suspend fun toggleFavoriteIcon(iconId: String): MoeResult<Unit>
    
    suspend fun isFavoriteIcon(iconId: String): Boolean

    // ==========================================
    // 热门分类
    // ==========================================
    
    fun getPopularCategories(limit: Int = 20): Flow<List<PopularCategory>>
    
    fun getPopularCategoriesByType(type: CategoryType): Flow<List<PopularCategory>>
    
    suspend fun addPopularCategory(category: PopularCategory): MoeResult<Unit>
    
    suspend fun incrementPopularCategoryUsage(id: String): MoeResult<Unit>

    // ==========================================
    // 默认分类
    // ==========================================
    
    suspend fun initializeDefaultCategories(): MoeResult<Unit>
    
    suspend fun getDefaultCategories(type: CategoryType): Flow<List<Category>>
}
