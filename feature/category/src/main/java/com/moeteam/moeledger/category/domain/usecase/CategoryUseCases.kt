package com.moeteam.moeledger.category.domain.usecase

import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.category.domain.model.*
import com.moeteam.moeledger.category.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ==========================================
// 获取所有分类 UseCase
// ==========================================

class GetAllCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(type: CategoryType? = null): Flow<List<Category>> {
        return if (type != null) {
            repository.getCategoriesByType(type)
        } else {
            repository.getAllCategories()
        }
    }
}

// ==========================================
// 获取分类树 UseCase
// ==========================================

class GetCategoryTreeUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(type: CategoryType): MoeResult<CategoryTree> {
        return repository.getCategoryTree(type)
    }
}

// ==========================================
// 创建分类 UseCase
// ==========================================

class CreateCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): MoeResult<String> {
        if (category.name.isBlank()) {
            return MoeResult.Error("分类名称不能为空")
        }
        
        if (category.name.length > 20) {
            return MoeResult.Error("分类名称不能超过20个字符")
        }
        
        return repository.createCategory(category)
    }
}

// ==========================================
// 更新分类 UseCase
// ==========================================

class UpdateCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): MoeResult<Unit> {
        if (category.name.isBlank()) {
            return MoeResult.Error("分类名称不能为空")
        }
        
        return repository.updateCategory(category)
    }
}

// ==========================================
// 删除分类 UseCase
// ==========================================

class DeleteCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.deleteCategory(id)
    }
}

// ==========================================
// 更新分类排序 UseCase
// ==========================================

class UpdateCategorySortOrderUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String, sortOrder: Int): MoeResult<Unit> {
        return repository.updateCategorySortOrder(id, sortOrder)
    }
}

// ==========================================
// 更新分类图标 UseCase
// ==========================================

class UpdateCategoryIconUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String, icon: Icon): MoeResult<Unit> {
        return repository.updateCategoryIcon(id, icon.id, icon.name, icon.type.name)
    }
}

// ==========================================
// 更新分类颜色 UseCase
// ==========================================

class UpdateCategoryColorUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String, color: String): MoeResult<Unit> {
        return repository.updateCategoryColor(id, color)
    }
}

// ==========================================
// 更新分类可见性 UseCase
// ==========================================

class UpdateCategoryVisibilityUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String, isHidden: Boolean): MoeResult<Unit> {
        return repository.updateCategoryVisibility(id, isHidden)
    }
}

// ==========================================
// 递增分类使用次数 UseCase
// ==========================================

class IncrementCategoryUsageUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String): MoeResult<Unit> {
        return repository.incrementCategoryUsage(id)
    }
}

// ==========================================
// 图标查询 UseCase
// ==========================================

class GetAllIconsUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(): List<Icon> {
        return repository.getAllIcons()
    }
}

class SearchIconsUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(query: String): List<Icon> {
        return repository.searchIcons(query)
    }
}

class GetIconsByCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(category: IconCategory): List<Icon> {
        return repository.getIconsByCategory(category)
    }
}

class GetPopularIconsUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(limit: Int = 20): List<Icon> {
        return repository.getPopularIcons(limit)
    }
}

class GetRecentlyUsedIconsUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(limit: Int = 10): List<Icon> {
        return repository.getRecentlyUsedIcons(limit)
    }
}

// ==========================================
// 图标收藏 UseCase
// ==========================================

class GetFavoriteIconsUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Icon>> {
        return repository.getFavoriteIcons()
    }
}

class ToggleFavoriteIconUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(iconId: String): MoeResult<Unit> {
        return repository.toggleFavoriteIcon(iconId)
    }
}

// ==========================================
// 热门分类 UseCase
// ==========================================

class GetPopularCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(limit: Int = 20): Flow<List<PopularCategory>> {
        return repository.getPopularCategories(limit)
    }
}

class AddPopularCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: PopularCategory): MoeResult<Unit> {
        return repository.addPopularCategory(category)
    }
}

// ==========================================
// 初始化默认分类 UseCase
// ==========================================

class InitializeDefaultCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(): MoeResult<Unit> {
        return repository.initializeDefaultCategories()
    }
}
