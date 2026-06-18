package com.moeteam.moeledger.debt.navigation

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
import com.moeteam.moeledger.debt.domain.model.DebtType
import com.moeteam.moeledger.debt.presentation.AddDebtScreen
import com.moeteam.moeledger.debt.presentation.DebtDetailScreen
import com.moeteam.moeledger.debt.presentation.DebtListScreen
import com.moeteam.moeledger.debt.presentation.RepaymentScreen
import com.moeteam.moeledger.debt.presentation.DebtStatsScreen
import com.moeteam.moeledger.debt.presentation.DebtViewModel

// ==========================================
// Navigation Routes
// ==========================================

object DebtRoutes {
    const val DEBT_LIST = "debts"
    const val DEBT_DETAIL = "debt/{debtId}"
    const val ADD_DEBT = "add_debt"
    const val ADD_DEBT_WITH_TYPE = "add_debt/{type}"
    const val EDIT_DEBT = "edit_debt/{debtId}"
    const val REPAYMENT = "repayment/{debtId}"
    const val DEBT_STATS = "debt_stats"
    
    fun debtDetail(debtId: String) = "debt/$debtId"
    fun addDebtWithType(type: String) = "add_debt/$type"
    fun editDebt(debtId: String) = "edit_debt/$debtId"
    fun repayment(debtId: String) = "repayment/$debtId"
}

// ==========================================
// Navigation Extension
// ==========================================

fun NavController.navigateToDebtList() {
    navigate(DebtRoutes.DEBT_LIST) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

fun NavController.navigateToDebtDetail(debtId: String) {
    navigate(DebtRoutes.debtDetail(debtId))
}

fun NavController.navigateToAddDebt() {
    navigate(DebtRoutes.ADD_DEBT)
}

fun NavController.navigateToAddDebtWithType(type: DebtType) {
    navigate(DebtRoutes.addDebtWithType(type.name))
}

fun NavController.navigateToEditDebt(debtId: String) {
    navigate(DebtRoutes.editDebt(debtId))
}

fun NavController.navigateToRepayment(debtId: String) {
    navigate(DebtRoutes.repayment(debtId))
}

fun NavController.navigateToDebtStats() {
    navigate(DebtRoutes.DEBT_STATS)
}

// ==========================================
// NavGraph Builder
// ==========================================

fun NavGraphBuilder.debtGraph(
    navController: NavController,
    onShowToast: (String) -> Unit = {},
    onShowSnackbar: (String) -> Unit = {}
) {
    // 借贷列表
    composable(
        route = DebtRoutes.DEBT_LIST,
        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300))
        }
    ) {
        val viewModel: DebtViewModel = hiltViewModel()
        
        DebtListScreen(
            viewModel = viewModel,
            onNavigateToDetail = { navController.navigateToDebtDetail(it) },
            onNavigateToAdd = { navController.navigateToAddDebt() },
            onNavigateToAddWithType = { navController.navigateToAddDebtWithType(it) },
            onNavigateToStats = { navController.navigateToDebtStats() },
            onShowToast = onShowToast
        )
    }
    
    // 借贷详情
    composable(
        route = DebtRoutes.DEBT_DETAIL,
        arguments = listOf(
            navArgument("debtId") { type = NavType.StringType }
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        DebtDetailScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRepayment = { navController.navigateToRepayment(it) },
            onNavigateToEdit = { navController.navigateToEditDebt(it) },
            onShowToast = onShowToast
        )
    }
    
    // 添加借贷
    composable(
        route = DebtRoutes.ADD_DEBT,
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        AddDebtScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 添加借贷 (指定类型)
    composable(
        route = DebtRoutes.ADD_DEBT_WITH_TYPE,
        arguments = listOf(
            navArgument("type") { type = NavType.StringType }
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        AddDebtScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 编辑借贷
    composable(
        route = DebtRoutes.EDIT_DEBT,
        arguments = listOf(
            navArgument("debtId") { type = NavType.StringType }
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        AddDebtScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 还款
    composable(
        route = DebtRoutes.REPAYMENT,
        arguments = listOf(
            navArgument("debtId") { type = NavType.StringType }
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        RepaymentScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onShowToast = onShowToast
        )
    }
    
    // 统计
    composable(
        route = DebtRoutes.DEBT_STATS,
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
        val viewModel: DebtViewModel = hiltViewModel()
        
        DebtStatsScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

@Composable
private fun DebtListScreen(
    viewModel: DebtViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToAddWithType: (DebtType) -> Unit,
    onNavigateToStats: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // TODO: 实现列表Screen
}

@Composable
private fun DebtDetailScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRepayment: (String) -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    // TODO: 实现详情Screen
}

@Composable
private fun AddDebtScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // TODO: 实现添加Screen
}

@Composable
private fun RepaymentScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    // TODO: 实现还款Screen
}

@Composable
private fun DebtStatsScreen(
    viewModel: DebtViewModel,
    onNavigateBack: () -> Unit
) {
    // TODO: 实现统计Screen
}
