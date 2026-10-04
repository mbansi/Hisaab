package com.bansi.hisaab.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.bansi.hisaab.data.local.UserPreferences
import com.bansi.hisaab.ui.advance.AddAdvanceScreen
import com.bansi.hisaab.ui.advance.AddAdvanceViewModel
import com.bansi.hisaab.ui.detail.CustomerDetailScreen
import com.bansi.hisaab.ui.detail.CustomerDetailViewModel
import com.bansi.hisaab.ui.home.HomeScreen
import com.bansi.hisaab.ui.home.HomeViewModel
import com.bansi.hisaab.ui.invoice.InvoicePreviewScreen
import com.bansi.hisaab.ui.navigation.Screen
import com.bansi.hisaab.ui.order.AddOrderScreen
import com.bansi.hisaab.ui.order.AddOrderViewModel
import com.bansi.hisaab.ui.profile.ProfileSetupScreen
import com.bansi.hisaab.ui.profile.ProfileSetupViewModel
import com.bansi.hisaab.ui.theme.HisaabTheme

@Composable
fun HisaabApp() {
    HisaabTheme {
        val context = LocalContext.current
        val userPreferences = remember { UserPreferences(context) }
        val startDestination = if (userPreferences.isSetupCompleted) Screen.Home else Screen.ProfileSetup

        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable<Screen.ProfileSetup> {
                val viewModel: ProfileSetupViewModel = hiltViewModel()
                ProfileSetupScreen(
                    onProfileCompleted = {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.ProfileSetup) { inclusive = true }
                        }
                    },
                    viewModel = viewModel
                )
            }

            composable<Screen.Home> {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    onCustomerClick = { customerId ->
                        navController.navigate(Screen.CustomerDetail(customerId))
                    },
                    onShareClick = { customerId ->
                        navController.navigate(Screen.InvoicePreview(customerId))
                    },
                    viewModel = viewModel
                )
            }

            composable<Screen.CustomerDetail> { backStackEntry ->
                val detailRoute = backStackEntry.toRoute<Screen.CustomerDetail>()
                val viewModel: CustomerDetailViewModel = hiltViewModel()
                CustomerDetailScreen(
                    customerId = detailRoute.customerId,
                    onBackClick = { navController.popBackStack() },
                    onAddOrderClick = {
                        navController.navigate(Screen.AddOrder(detailRoute.customerId))
                    },
                    onAddAdvanceClick = {
                        navController.navigate(Screen.AddAdvance(detailRoute.customerId))
                    },
                    onPreviewInvoiceClick = {
                        navController.navigate(Screen.InvoicePreview(detailRoute.customerId))
                    },
                    viewModel = viewModel
                )
            }

            composable<Screen.AddOrder> {
                val viewModel: AddOrderViewModel = hiltViewModel()
                AddOrderScreen(
                    onBackClick = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable<Screen.AddAdvance> {
                val viewModel: AddAdvanceViewModel = hiltViewModel()
                AddAdvanceScreen(
                    onBackClick = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable<Screen.InvoicePreview> { backStackEntry ->
                val previewRoute = backStackEntry.toRoute<Screen.InvoicePreview>()
                InvoicePreviewScreen(
                    customerId = previewRoute.customerId,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
