package com.example.antoniusbarber.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.antoniusbarber.ui.view.admin.AdminHomeScreen
import com.example.antoniusbarber.ui.view.admin.ManageBarberScreen
import com.example.antoniusbarber.ui.view.admin.ManageBookingScreen
import com.example.antoniusbarber.ui.view.admin.ManageCustomerScreen
import com.example.antoniusbarber.ui.view.admin.ManageReviewScreen
import com.example.antoniusbarber.ui.view.admin.ManageServiceScreen
import com.example.antoniusbarber.ui.view.auth.LoginScreen
import com.example.antoniusbarber.ui.view.auth.RegisterScreen
import com.example.antoniusbarber.ui.view.customer.BarberDetailScreen
import com.example.antoniusbarber.ui.view.customer.BarberListScreen
import com.example.antoniusbarber.ui.view.customer.BookingEditScreen
import com.example.antoniusbarber.ui.view.customer.BookingFormScreen
import com.example.antoniusbarber.ui.view.customer.BookingHistoryScreen
import com.example.antoniusbarber.ui.view.customer.CustomerHomeScreen
import com.example.antoniusbarber.ui.view.customer.ReviewFormScreen
import com.example.antoniusbarber.ui.view.customer.ServiceListScreen
import com.example.antoniusbarber.ui.view.profile.ProfileScreen
import com.example.antoniusbarber.viewmodel.AuthViewModel

/**
 * Titik masuk seluruh navigasi.
 * Start destination ditentukan dari sesi tersimpan: login, beranda Customer, atau dashboard Admin.
 */
@Composable
fun AntoniusBarberApp(authViewModel: AuthViewModel = viewModel()) {
    val isLoading by authViewModel.isLoading.collectAsState()
    val user by authViewModel.user.collectAsState()

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()

    val startDestination = when {
        user == null -> Routes.LOGIN
        user?.isAdmin == true -> Routes.ADMIN_HOME
        else -> Routes.CUSTOMER_HOME
    }

    val logout: () -> Unit = {
        authViewModel.logout {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                onSuccess = { loggedUser ->
                    val destination = if (loggedUser.isAdmin) {
                        Routes.ADMIN_HOME
                    } else {
                        Routes.CUSTOMER_HOME
                    }

                    navController.navigate(destination) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onRegistered = {
                    authViewModel.clearMessage()
                    navController.popBackStack()
                },
            )
        }

        // ---------- Customer ----------

        composable(Routes.CUSTOMER_HOME) {
            CustomerHomeScreen(navController = navController, user = user)
        }

        composable(Routes.CUSTOMER_SERVICES) {
            ServiceListScreen(navController = navController)
        }

        composable(Routes.CUSTOMER_BARBERS) {
            BarberListScreen(navController = navController)
        }

        composable(Routes.CUSTOMER_BOOKINGS) {
            BookingHistoryScreen(navController = navController)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                navController = navController,
                user = user,
                onLogout = logout,
            )
        }

        composable(
            route = Routes.BARBER_DETAIL,
            arguments = listOf(navArgument("barberId") { type = NavType.StringType }),
        ) { entry ->
            BarberDetailScreen(
                navController = navController,
                barberId = entry.arguments?.getString("barberId").orEmpty(),
            )
        }

        composable(
            route = Routes.BOOKING_FORM,
            arguments = listOf(
                navArgument("barberId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("serviceId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            BookingFormScreen(
                navController = navController,
                initialBarberId = entry.arguments?.getString("barberId").orEmpty(),
                initialServiceId = entry.arguments?.getString("serviceId").orEmpty(),
            )
        }

        composable(
            route = Routes.REVIEW_FORM,
            arguments = listOf(
                navArgument("bookingId") { type = NavType.StringType },
                navArgument("barberId") { type = NavType.StringType },
                navArgument("reviewId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { entry ->
            ReviewFormScreen(
                navController = navController,
                bookingId = entry.arguments?.getString("bookingId").orEmpty(),
                barberId = entry.arguments?.getString("barberId").orEmpty(),
                reviewId = entry.arguments?.getString("reviewId").orEmpty(),
            )
        }

        composable(
            route = Routes.BOOKING_EDIT,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType }),
        ) { entry ->
            BookingEditScreen(
                navController = navController,
                bookingId = entry.arguments?.getString("bookingId").orEmpty(),
            )
        }

        // ---------- Admin ----------

        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                navController = navController,
                user = user,
                onLogout = logout,
            )
        }

        composable(Routes.ADMIN_SERVICES) {
            ManageServiceScreen(navController = navController)
        }

        composable(Routes.ADMIN_BARBERS) {
            ManageBarberScreen(navController = navController)
        }

        composable(Routes.ADMIN_BOOKINGS) {
            ManageBookingScreen(navController = navController)
        }

        composable(Routes.ADMIN_REVIEWS) {
            ManageReviewScreen(navController = navController)
        }

        composable(Routes.ADMIN_CUSTOMERS) {
            ManageCustomerScreen(navController = navController)
        }
    }
}
