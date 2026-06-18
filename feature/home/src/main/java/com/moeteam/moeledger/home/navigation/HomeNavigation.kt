package com.moeteam.moeledger.home.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.moeteam.moeledger.home.presentation.HomeScreen
import com.moeteam.moeledger.home.presentation.HomeViewModel

// ==========================================
// Navigation Routes
// ==========================================

object HomeRoutes {
    const val HOME = "home"
    const val TRANSACTION_DETAIL = "transaction/{transactionId}"
    const val TRANSACTION_LIST = "transactions"
    const val ADD_TRANSACTION = "add_transaction"
    const val BUDGET = "budget"
    const val ASSETS = "assets"
    const val RECEIVABLES = "receivables"
    const val PAYABLES = "payables"
    const val AI_ANALYSIS = "ai_analysis"
    const val CATEGORY_REPORT = "category_report"
    
    fun transactionDetail(transactionId: String) = "transaction/$transactionId"
    fun transactionList(type: String? = null) = 
        if (type != null) "transactions?type=$type" else "transactions"
}

// ==========================================
// Navigation Extension
// ==========================================

fun NavController.navigateToHome() {
    navigate(HomeRoutes.HOME) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

fun NavController.navigateToTransactionDetail(transactionId: String) {
    navigate(HomeRoutes.transactionDetail(transactionId))
}

fun NavController.navigateToTransactionList(type: String? = null) {
    navigate(HomeRoutes.transactionList(type))
}

fun NavController.navigateToAddTransaction() {
    navigate(HomeRoutes.ADD_TRANSACTION)
}

fun NavController.navigateToBudget() {
    navigate(HomeRoutes.BUDGET)
}

fun NavController.navigateToAssets() {
    navigate(HomeRoutes.ASSETS)
}

fun NavController.navigateToReceivables() {
    navigate(HomeRoutes.RECEIVABLES)
}

fun NavController.navigateToPayables() {
    navigate(HomeRoutes.PAYABLES)
}

fun NavController.navigateToAiAnalysis() {
    navigate(HomeRoutes.AI_ANALYSIS)
}

fun NavController.navigateToCategoryReport() {
    navigate(HomeRoutes.CATEGORY_REPORT)
}

// ==========================================
// NavGraph Builder
// ==========================================

fun NavGraphBuilder.homeGraph(
    navController: NavController,
    onShowToast: (String) -> Unit = {},
    onShowSnackbar: (String) -> Unit = {}
) {
    composable(
        route = HomeRoutes.HOME,
        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300))
        }
    ) {
        val viewModel: HomeViewModel = hiltViewModel()
        
        HomeScreen(
            viewModel = viewModel,
            onNavigateToTransaction = { transactionId ->
                navController.navigateToTransactionDetail(transactionId)
            },
            onNavigateToTransactionList = { type ->
                navController.navigateToTransactionList(type?.name)
            },
            onNavigateToAddTransaction = {
                navController.navigateToAddTransaction()
            },
            onNavigateToBudget = {
                navController.navigateToBudget()
            },
            onNavigateToAssets = {
                navController.navigateToAssets()
            },
            onNavigateToReceivables = {
                navController.navigateToReceivables()
            },
            onNavigateToPayables = {
                navController.navigateToPayables()
            },
            onNavigateToAiAnalysis = {
                navController.navigateToAiAnalysis()
            },
            onNavigateToCategoryReport = {
                navController.navigateToCategoryReport()
            },
            onShowToast = onShowToast,
            onShowSnackbar = onShowSnackbar
        )
    }
}

// ==========================================
// 全局导航图
// ==========================================

@Composable
fun MoeNavHost(
    modifier: Modifier = Modifier,
    startDestination: String = HomeRoutes.HOME
) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        // 首页
        homeGraph(
            navController = navController,
            onShowToast = { /* 处理 Toast */ },
            onShowSnackbar = { /* 处理 Snackbar */ }
        )
        
        // 其他模块路由...
        // feature:transaction
        // feature:budget
        // feature:report
        // feature:settings
    }
}
