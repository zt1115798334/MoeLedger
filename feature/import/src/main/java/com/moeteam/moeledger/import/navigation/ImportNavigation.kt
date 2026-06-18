package com.moeteam.moeledger.import.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.moeteam.moeledger.import.presentation.ImportViewModel

// ==========================================
// Navigation Routes
// ==========================================

object ImportRoutes {
    const val IMPORT_MAIN = "import"
    const val IMPORT_PREVIEW = "import/preview"
    const val IMPORT_CONFIG = "import/config"
    const val IMPORT_RESULT = "import/result"
    const val IMPORT_HISTORY = "import/history"
    const val IMPORT_DETAIL = "import/detail/{importId}"
    const val CATEGORY_MAPPING = "import/category_mapping"
    
    fun importDetail(importId: String) = "import/detail/$importId"
}

// ==========================================
// Navigation Extension
// ==========================================

fun NavController.navigateToImport() {
    navigate(ImportRoutes.IMPORT_MAIN) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

fun NavController.navigateToImportPreview() {
    navigate(ImportRoutes.IMPORT_PREVIEW)
}

fun NavController.navigateToImportConfig() {
    navigate(ImportRoutes.IMPORT_CONFIG)
}

fun NavController.navigateToImportResult() {
    navigate(ImportRoutes.IMPORT_RESULT)
}

fun NavController.navigateToImportHistory() {
    navigate(ImportRoutes.IMPORT_HISTORY)
}

fun NavController.navigateToImportDetail(importId: String) {
    navigate(ImportRoutes.importDetail(importId))
}

fun NavController.navigateToCategoryMapping() {
    navigate(ImportRoutes.CATEGORY_MAPPING)
}

// ==========================================
// NavGraph Builder
// ==========================================

fun NavGraphBuilder.importGraph(
    navController: NavController,
    onShowToast: (String) -> Unit = {},
    onShowSnackbar: (String) -> Unit = {}
) {
    // 导入主界面
    composable(
        route = ImportRoutes.IMPORT_MAIN,
        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300))
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportMainScreen(
        //     viewModel = viewModel,
        //     onNavigateToPreview = { navController.navigateToImportPreview() },
        //     onNavigateToHistory = { navController.navigateToImportHistory() },
        //     onNavigateToCategoryMapping = { navController.navigateToCategoryMapping() },
        //     onShowToast = onShowToast
        // )
    }
    
    // 预览界面
    composable(
        route = ImportRoutes.IMPORT_PREVIEW,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportPreviewScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onNavigateToConfig = { navController.navigateToImportConfig() },
        //     onShowToast = onShowToast
        // )
    }
    
    // 配置界面
    composable(
        route = ImportRoutes.IMPORT_CONFIG,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportConfigScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onNavigateToResult = { navController.navigateToImportResult() },
        //     onShowToast = onShowToast
        // )
    }
    
    // 结果界面
    composable(
        route = ImportRoutes.IMPORT_RESULT,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportResultScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onNavigateToHistory = { navController.navigateToImportHistory() },
        //     onShowToast = onShowToast
        // )
    }
    
    // 历史界面
    composable(
        route = ImportRoutes.IMPORT_HISTORY,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportHistoryScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onNavigateToDetail = { navController.navigateToImportDetail(it) },
        //     onShowToast = onShowToast
        // )
    }
    
    // 导入详情
    composable(
        route = ImportRoutes.IMPORT_DETAIL,
        arguments = listOf(
            navArgument("importId") { type = NavType.StringType }
        ),
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // ImportDetailScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onShowToast = onShowToast
        // )
    }
    
    // 分类映射
    composable(
        route = ImportRoutes.CATEGORY_MAPPING,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: ImportViewModel = hiltViewModel()
        
        // CategoryMappingScreen(
        //     viewModel = viewModel,
        //     onNavigateBack = { navController.popBackStack() },
        //     onShowToast = onShowToast
        // )
    }
}
