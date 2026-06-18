package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.admin.AdminDashboardScreen
import com.example.myapplication.ui.admin.AddMovieScreen
import com.example.myapplication.ui.admin.CreateHallScreen
import com.example.myapplication.ui.admin.CreateShowtimeScreen
import com.example.myapplication.ui.admin.OrderListScreen
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.customer.HomeScreen
import com.example.myapplication.ui.customer.SeatSelectScreen
import com.example.myapplication.ui.customer.ShowtimeSelectScreen
import com.example.myapplication.ui.customer.TicketHistoryScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        // Màn hình đăng nhập chung
        composable("login") {
            LoginScreen(
                onNavigateToAdmin = {
                    navController.navigate("admin_dashboard") { popUpTo("login") { inclusive = true } }
                },
                onNavigateToCustomer = {
                    navController.navigate("customer_home") { popUpTo("login") { inclusive = true } }
                }
            )
        }

        // PHÂN HỆ NGƯỜI BÁN (ADMIN)
        composable("admin_dashboard") { AdminDashboardScreen(navController) }
        composable("add_movie") {
            AddMovieScreen(onBack = { navController.popBackStack() })
        }

        // PHÂN HỆ NGƯỜI MUA (CUSTOMER)
        composable("customer_home") { HomeScreen(navController) }

        // Thêm các màn hình này vào bên dưới mục PHÂN HỆ NGƯỜI BÁN (ADMIN) trong NavGraph.kt
        composable("create_hall") {
            CreateHallScreen(onBack = { navController.popBackStack() })
        }
        composable("create_showtime") {
            CreateShowtimeScreen(onBack = { navController.popBackStack() })
        }
        // Chỉnh lại dòng này trong file NavGraph.kt của bạn
        composable("order_list") {
            OrderListScreen(onBack = { navController.popBackStack() })
        }

        // Thêm 3 dòng này vào ngay bên dưới vị trí định nghĩa "customer_home" trong AppNavigation.kt nhé:

        composable("customer_home") { HomeScreen(navController) }

        composable("select_showtime/{movieId}/{movieTitle}") { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
            val movieTitle = backStackEntry.arguments?.getString("movieTitle") ?: ""
            ShowtimeSelectScreen(navController, movieId, movieTitle)
        }

        composable("select_seat/{showtimeId}") { backStackEntry ->
            val showtimeId = backStackEntry.arguments?.getString("showtimeId") ?: ""
            SeatSelectScreen(navController, showtimeId)
        }

        // Thêm dòng định tuyến này vào trong NavHost của file AppNavigation.kt
        composable("ticket_history") {
            TicketHistoryScreen(navController)
        }
    }
}