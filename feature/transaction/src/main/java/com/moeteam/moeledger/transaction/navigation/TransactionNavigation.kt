package com.moeteam.moeledger.transaction.navigation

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
import androidx.navigation.navArgument
import com.moeteam.moeledger.transaction.presentation.AddTransactionScreen
import com.moeteam.moeledger.transaction.presentation.TransactionViewModel

// ==========================================
// Navigation Routes
// ==========================================

object TransactionRoutes {
    const val ADD_TRANSACTION = "add_transaction"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}"
    const val QUICK_ADD = "quick_add"
    const val TEMPLATE_ADD = "template_add/{templateId}"
    const val VOICE_ADD = "voice_add"
    const val TRANSACTION_LIST = "transactions"
    const val TRANSACTION_DETAIL = "transaction/{transactionId}"
    
    fun editTransaction(transactionId: String) = "edit_transaction/$transactionId"
    fun templateAdd(templateId: String) = "template_add/$templateId"
    fun transactionDetail(transactionId: String) = "transaction/$transactionId"
}

// ==========================================
// Navigation Extension
// ==========================================

fun NavController.navigateToAddTransaction() {
    navigate(TransactionRoutes.ADD_TRANSACTION)
}

fun NavController.navigateToEditTransaction(transactionId: String) {
    navigate(TransactionRoutes.editTransaction(transactionId))
}

fun NavController.navigateToQuickAdd() {
    navigate(TransactionRoutes.QUICK_ADD)
}

fun NavController.navigateToTemplateAdd(templateId: String) {
    navigate(TransactionRoutes.templateAdd(templateId))
}

fun NavController.navigateToVoiceAdd() {
    navigate(TransactionRoutes.VOICE_ADD)
}

fun NavController.navigateToTransactionDetail(transactionId: String) {
    navigate(TransactionRoutes.transactionDetail(transactionId))
}

// ==========================================
// NavGraph Builder
// ==========================================

fun NavGraphBuilder.transactionGraph(
    navController: NavController,
    onShowToast: (String) -> Unit = {},
    onShowSnackbar: (String) -> Unit = {}
) {
    // 添加交易
    composable(
        route = TransactionRoutes.ADD_TRANSACTION,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: TransactionViewModel = hiltViewModel()
        
        AddTransactionScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 快速记账
    composable(
        route = TransactionRoutes.QUICK_ADD,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: TransactionViewModel = hiltViewModel()
        
        AddTransactionScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 模板记账
    composable(
        route = TransactionRoutes.TEMPLATE_ADD,
        arguments = listOf(
            navArgument("templateId") { type = NavType.StringType }
        ),
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: TransactionViewModel = hiltViewModel()
        
        AddTransactionScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 语音记账
    composable(
        route = TransactionRoutes.VOICE_ADD,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: TransactionViewModel = hiltViewModel()
        
        AddTransactionScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 编辑交易
    composable(
        route = TransactionRoutes.EDIT_TRANSACTION,
        arguments = listOf(
            navArgument("transactionId") { type = NavType.StringType }
        ),
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(300)
            )
        }
    ) {
        val viewModel: TransactionViewModel = hiltViewModel()
        
        AddTransactionScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
}
