package com.example.laundrygo.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.laundrygo.screens.RoleSelectionScreen
import com.example.laundrygo.screens.auth.login.LoginCustomerScreen
import com.example.laundrygo.screens.auth.login.LoginOwnerScreen
import com.example.laundrygo.screens.auth.signup.SignupCustomerScreen
import com.example.laundrygo.screens.customer.CustomerHomeScreen
import com.example.laundrygo.screens.customer.CustomerProfileScreen
import com.example.laundrygo.screens.customer.CustomerShopScreen
import com.example.laundrygo.screens.owner.BusinessInfoScreen
import com.example.laundrygo.screens.owner.OwnerDashboardScreen
import com.example.laundrygo.screens.owner.OwnerInventoryScreen
import com.example.laundrygo.screens.owner.OwnerOrderListScreen
import com.example.laundrygo.screens.owner.OwnerPendingScreen
import com.example.laundrygo.screens.owner.OwnerReportingScreen
import com.example.laundrygo.screens.owner.OwnerShopSettingsScreen
import com.example.laundrygo.screens.owner.ShopInfoScreen

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "role"
    ) {

        composable("role") {
            RoleSelectionScreen(navController)
        }

        composable("signup_customer") {
            SignupCustomerScreen(navController)
        }

        composable("customer_login") {
            LoginCustomerScreen(navController)
        }

        composable("customer_home") {
            CustomerHomeScreen(navController)
        }

        composable("customer_profile") {
            CustomerProfileScreen(navController)
        }

        composable("customer_shop") {
            CustomerShopScreen(navController)
        }

        composable("signup_owner") {
            ShopInfoScreen(navController)
        }

        composable("business_info") {
            BusinessInfoScreen(navController)
        }

        composable("owner_pending") {
            OwnerPendingScreen(navController)
        }

        composable("owner_login") {
            LoginOwnerScreen(navController)
        }

        composable("owner_dashboard") {
            OwnerDashboardScreen(navController)
        }

        composable("owner_orders") {
            OwnerOrderListScreen(navController)
        }

        composable("owner_inventory") {
            OwnerInventoryScreen(navController)
        }

        composable("owner_reports") {
            OwnerReportingScreen(navController)
        }

        composable("owner_settings") {
            OwnerShopSettingsScreen(navController)
        }
    }
}