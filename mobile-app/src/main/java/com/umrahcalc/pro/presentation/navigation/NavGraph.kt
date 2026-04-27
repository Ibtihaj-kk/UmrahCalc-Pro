package com.umrahcalc.pro.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Scaffold
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.umrahcalc.pro.di.ViewModelProvider
import com.umrahcalc.pro.presentation.components.BottomNavigationBar
import com.umrahcalc.pro.presentation.screens.LoginScreen
import com.umrahcalc.pro.presentation.screens.SignupScreen
import com.umrahcalc.pro.presentation.SubscriptionScreen
import com.umrahcalc.pro.presentation.screens.CalendarScreen
import com.umrahcalc.pro.presentation.screens.DashboardScreen
import com.umrahcalc.pro.presentation.screens.ProfitDashboardScreen
import com.umrahcalc.pro.presentation.screens.QuoteEditorScreen
import com.umrahcalc.pro.presentation.screens.QuotesListScreen
import com.umrahcalc.pro.presentation.screens.TemplatesListScreen
import com.umrahcalc.pro.presentation.viewmodel.CalendarViewModel
import com.umrahcalc.pro.presentation.viewmodel.SubscriptionViewModel
import com.umrahcalc.pro.presentation.viewmodel.UserViewModel
import com.umrahcalc.pro.presentation.viewmodel.DashboardViewModel
import com.umrahcalc.pro.presentation.viewmodel.ProfitViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuoteViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuotesListViewModel
import com.umrahcalc.pro.presentation.viewmodel.ShareViewModel
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel

object AppRoutes {
    const val Dashboard = "dashboard"
    const val QuotesList = "quotes_list"
    const val Calendar = "calendar"
    const val Templates = "templates"
    const val Profit = "profit"
    const val QuoteEditor = "quote_editor"
    const val Login = "login"
    const val Signup = "signup"
    const val Subscription = "subscription"
    const val QuoteIdArg = "quoteId"
    const val QuoteEditorRoute = "$QuoteEditor?$QuoteIdArg={$QuoteIdArg}"

    fun quoteEditorRoute(quoteId: String?): String {
        return if (quoteId.isNullOrBlank()) {
            QuoteEditor
        } else {
            "$QuoteEditor?$QuoteIdArg=$quoteId"
        }
    }
}

@kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun UmrahCalcNavGraph(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val factory = ViewModelProvider.provideFactory(LocalContext.current)
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val topLevelRoutes = setOf(AppRoutes.Dashboard, AppRoutes.QuotesList, AppRoutes.Calendar, AppRoutes.Templates, AppRoutes.Profit)

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onDashboardClick = {
                        navController.navigate(AppRoutes.Dashboard) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onQuotesClick = {
                        navController.navigate(AppRoutes.QuotesList) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCalendarClick = {
                        navController.navigate(AppRoutes.Calendar) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onTemplatesClick = {
                        navController.navigate(AppRoutes.Templates) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onProfitClick = {
                        navController.navigate(AppRoutes.Profit) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.Login,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AppRoutes.Login) {
                val userViewModel: UserViewModel = viewModel(factory = factory)
                LoginScreen(
                    viewModel = userViewModel,
                    onNavigateToRoot = {
                        navController.navigate(AppRoutes.Dashboard) {
                            popUpTo(AppRoutes.Login) { inclusive = true }
                        }
                    },
                    onNavigateToSignup = {
                        navController.navigate(AppRoutes.Signup)
                    }
                )
            }

            composable(route = AppRoutes.Signup) {
                val userViewModel: UserViewModel = viewModel(factory = factory)
                SignupScreen(
                    viewModel = userViewModel,
                    onNavigateToRoot = {
                        navController.navigate(AppRoutes.Dashboard) {
                            popUpTo(AppRoutes.Signup) { inclusive = true }
                            popUpTo(AppRoutes.Login) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(route = AppRoutes.Subscription) {
                val subscriptionViewModel: SubscriptionViewModel = viewModel(factory = factory)
                SubscriptionScreen(
                    viewModel = subscriptionViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(route = AppRoutes.Dashboard) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                val userViewModel: UserViewModel = viewModel(factory = factory)
                val isAuthenticated by userViewModel.isAuthenticated.collectAsState()

                LaunchedEffect(isAuthenticated) {
                    if (!isAuthenticated) {
                        navController.navigate(AppRoutes.Login) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onSubscriptionClick = {
                        navController.navigate(AppRoutes.Subscription)
                    },
                    onLogoutClick = {
                        userViewModel.logout()
                    }
                )
            }

            composable(route = AppRoutes.QuotesList) {
                val quotesListViewModel: QuotesListViewModel = viewModel(factory = factory)
                val shareViewModel: ShareViewModel = viewModel(factory = factory)
                QuotesListScreen(
                    viewModel = quotesListViewModel,
                    shareViewModel = shareViewModel,
                    onCreateQuote = { navController.navigate(AppRoutes.quoteEditorRoute(null)) },
                    onEditQuote = { quoteId ->
                        navController.navigate(AppRoutes.quoteEditorRoute(quoteId))
                    }
                )
            }

            composable(route = AppRoutes.Calendar) {
                val calendarViewModel: CalendarViewModel = viewModel(factory = factory)
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onCreateQuote = { navController.navigate(AppRoutes.quoteEditorRoute(null)) },
                    onEditQuote = { quoteId ->
                        navController.navigate(AppRoutes.quoteEditorRoute(quoteId))
                    }
                )
            }

            composable(route = AppRoutes.Templates) {
                val templateViewModel: TemplateViewModel = viewModel(factory = factory)
                TemplatesListScreen(
                    viewModel = templateViewModel,
                    onEditQuote = { quoteId ->
                        navController.navigate(AppRoutes.quoteEditorRoute(quoteId))
                    }
                )
            }

            composable(route = AppRoutes.Profit) {
                val profitViewModel: ProfitViewModel = viewModel(factory = factory)
                ProfitDashboardScreen(viewModel = profitViewModel)
            }

            composable(
                route = AppRoutes.QuoteEditorRoute,
                arguments = listOf(
                    navArgument(AppRoutes.QuoteIdArg) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val quoteId = backStackEntry.arguments?.getString(AppRoutes.QuoteIdArg)
                val quoteViewModel: QuoteViewModel = viewModel(factory = factory)
                val templateViewModel: TemplateViewModel = viewModel(factory = factory)
                val shareViewModel: ShareViewModel = viewModel(factory = factory)
                QuoteEditorScreen(
                    viewModel = quoteViewModel,
                    templateViewModel = templateViewModel,
                    shareViewModel = shareViewModel,
                    quoteId = quoteId,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenDashboard = {
                        navController.navigate(AppRoutes.Dashboard) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenQuotesList = {
                        navController.navigate(AppRoutes.QuotesList) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenSubscription = {
                        navController.navigate(AppRoutes.Subscription)
                    }
                )
            }
        }
    }
}
