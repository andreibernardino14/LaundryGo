package com.example.laundrygo.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.laundrygo.screens.*
import com.example.laundrygo.screens.auth.login.*
import com.example.laundrygo.screens.auth.signup.*
import com.example.laundrygo.screens.customer.*
import com.example.laundrygo.screens.owner.*

@Composable
fun AppNavGraph(
    navController: NavHostController
) {

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        /* ================= SPLASH ================= */

        composable("splash") {

            SplashScreen(

                onCustomerLoggedIn = {
                    navController.navigate("customer_main") {
                        popUpTo("splash") { inclusive = true }
                    }
                },

                onOwnerLoggedIn = {
                    navController.navigate("owner_dashboard") {
                        popUpTo("splash") { inclusive = true }
                    }
                },

                onNotLoggedIn = {
                    navController.navigate("role_selection") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("role_selection") {
            RoleSelectionScreen(navController)
        }

        /* ================= AUTH ================= */

        composable("login_customer") {
            LoginCustomerScreen(navController)
        }

        composable("signup_customer") {
            SignupCustomerScreen(navController)
        }

        composable("login_owner") {
            LoginOwnerScreen(navController)
        }

        composable("signup_owner") {
            SignupOwnerScreen(navController)
        }

        /* ================= CUSTOMER ================= */

        composable("customer_main") {
            CustomerMainScreen(rootNavController = navController)
        }

        composable("customer_home") {
            CustomerHomeScreen(navController)
        }

        composable("customer_orders") {
            MyOrdersScreen(navController)
        }

        composable(
            route = "customer_shop/{shopId}",
            arguments = listOf(
                navArgument("shopId") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val shopId =
                backStackEntry.arguments?.getString("shopId") ?: ""

            CustomerShopScreen(
                navController = navController,
                shopId = shopId
            )
        }

        /* ================= SERVICE DETAIL ================= */

        composable(
            route = "service_detail/{shopId}/{serviceName}/{price}/{orderType}",
            arguments = listOf(
                navArgument("shopId") { type = NavType.StringType },
                navArgument("serviceName") { type = NavType.StringType },
                navArgument("price") { type = NavType.StringType },
                navArgument("orderType") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val shopId =
                backStackEntry.arguments?.getString("shopId") ?: ""

            val serviceName =
                backStackEntry.arguments?.getString("serviceName") ?: ""

            val price =
                backStackEntry.arguments?.getString("price") ?: "0"

            val orderType =
                backStackEntry.arguments?.getString("orderType") ?: "Walk-In"

            ServiceDetailScreen(
                navController = navController,
                shopId = shopId,
                serviceName = serviceName,
                price = price,
                orderType = orderType
            )
        }

        /* ================= CHECKOUT ================= */

        composable(
            route = "checkout/{shopId}/{serviceName}/{price}/{orderType}/{bags}",
            arguments = listOf(
                navArgument("shopId") { type = NavType.StringType },
                navArgument("serviceName") { type = NavType.StringType },
                navArgument("price") { type = NavType.StringType },
                navArgument("orderType") { type = NavType.StringType },
                navArgument("bags") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val shopId =
                backStackEntry.arguments?.getString("shopId") ?: ""

            val serviceName =
                backStackEntry.arguments?.getString("serviceName") ?: ""

            val price =
                backStackEntry.arguments?.getString("price") ?: "0"

            val orderType =
                backStackEntry.arguments?.getString("orderType") ?: "Walk-In"

            val bags =
                backStackEntry.arguments?.getString("bags") ?: "1"

            CheckoutScreen(
                navController = navController,
                shopId = shopId,
                serviceName = serviceName,
                price = price,
                orderType = orderType,
                bags = bags
            )
        }

        /* ================= RATE ORDER ================= */

        composable(
            route = "rate_order_screen/{orderId}/{shopId}",
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType },
                navArgument("shopId") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val orderId =
                backStackEntry.arguments?.getString("orderId") ?: ""

            val shopId =
                backStackEntry.arguments?.getString("shopId") ?: ""

            RateOrderScreen(
                navController = navController,
                orderId = orderId,
                shopId = shopId
            )
        }

        composable("notifications") {
            NotificationsScreen(navController)
        }

        composable("chats") {
            ChatsScreen(navController)
        }

        composable("profile_settings") {
            ProfileSettingsScreen(navController)
        }

        composable("saved_addresses") {
            SavedAddressesScreen(navController)
        }

        composable("user_manual") {
            UserManualScreen(navController)
        }

        /* ================= CUSTOMER CHAT ================= */

        composable(
            route = "chat/{ownerId}/{shopName}",
            arguments = listOf(
                navArgument("ownerId") { type = NavType.StringType },
                navArgument("shopName") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val ownerId =
                backStackEntry.arguments?.getString("ownerId") ?: ""

            val shopName =
                backStackEntry.arguments?.getString("shopName") ?: ""

            ChatDetailedScreen(
                navController = navController,
                ownerId = ownerId,
                shopName = shopName
            )
        }

        /* ================= OWNER ================= */

        composable("business_info") {
            BusinessInformationScreen(navController)
        }

        composable("owner_pending") {
            OwnerPendingScreen(navController)
        }

        composable("owner_dashboard") {
            OwnerDashboardScreen(navController)
        }

        composable("owner_inventory") {
            OwnerInventoryScreen(navController)
        }

        composable("owner_orders") {
            OwnerOrderListScreen(navController)
        }

        composable("owner_notifications") {
            OwnerNotificationsScreen(navController)
        }

        composable("owner_chats") {
            OwnerChatsScreen(navController)
        }

        composable("shop_reviews") {
            ShopReviewsScreen(navController = navController)
        }

        composable("owner_settings") {
            OwnerShopSettingsScreen(navController)
        }
        composable("archived_orders") {
            ArchivedOrdersScreen(navController)
        }

        /* ================= OWNER CHAT ================= */

        composable(
            route = "owner_chat/{customerId}/{customerName}",
            arguments = listOf(
                navArgument("customerId") { type = NavType.StringType },
                navArgument("customerName") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val customerId =
                backStackEntry.arguments?.getString("customerId") ?: ""

            val customerName =
                backStackEntry.arguments?.getString("customerName") ?: ""

            OwnerChatDetailedScreen(
                navController = navController,
                customerId = customerId,
                customerName = customerName
            )
        }
    }
}