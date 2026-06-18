package com.example.ck_fashionshopadmin.client

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

import com.example.ck_fashionshopadmin.client.views.*
import com.example.ck_fashionshopadmin.controller.AuthController
import com.example.ck_fashionshopadmin.controller.CartController
import com.example.ck_fashionshopadmin.model.CartItem
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigator(startRoute: String) {

    val navController = rememberNavController()
    val authController = remember { AuthController() }
    val cartController = remember { CartController() }

    // 🔥 QUAN TRỌNG: Lắng nghe route từ MainActivity truyền vào
    LaunchedEffect(startRoute) {
        if (startRoute != "welcome" && startRoute != "main") {
            navController.navigate(startRoute) {
                // Tránh việc quay lại màn hình checkout sau khi đã thành công
                popUpTo("main") { inclusive = false }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            LaunchedEffect(Unit) {
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    navController.navigate("main") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            }
            WelcomeScreen(onGetStarted = { navController.navigate("login") })
        }

        composable("login") { LoginScreen(navController = navController, authController = authController, signIn = {}) }
        composable("signup") { SignupScreen(navController = navController, authController = authController) }
        composable("forgot_password") { ForgotPasswordScreen(navController) }

        composable("verify/{email}") { backStack ->
            val email = backStack.arguments?.getString("email") ?: ""
            VerifyCodeScreen(navController, email)
        }

        composable("cart") { CartScreen(navController = navController, cartController = cartController) }
        
        composable("checkout") {
            CheckoutScreen(
                onBackClick = { navController.navigateUp() },
                navController = navController,
                cartController = cartController
            )
        }
        composable(
            "order_tracking/{orderId}"
        ) { backStackEntry ->

            val orderId =
                backStackEntry.arguments
                    ?.getString("orderId")
                    ?: ""

            OrderTrackingScreen(
                orderId = orderId,
                navController = navController
            )
        }

        // Định nghĩa route với query parameter
        composable(
            route = "payment_success?orderId={orderId}",
            arguments = listOf(
                navArgument("orderId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            PaymentSuccessScreen(navController = navController, orderId = orderId)
        }

        composable("buy_now_checkout/{productId}/{name}/{price}/{image}/{quantity}/{size}/{color}/{brand}") { backStack ->
            val item = CartItem(

                id = backStack.arguments?.getString("productId") ?: "",
                userId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
                productId = backStack.arguments?.getString("productId")?.toLongOrNull() ?: 0L,
                productName = backStack.arguments?.getString("name") ?: "",
                productPrice = backStack.arguments?.getString("price")?.toDoubleOrNull() ?: 0.0,
                productImage = backStack.arguments?.getString("image") ?: "",
                productBrand = backStack.arguments?.getString("brand") ?: "",
                quantity = backStack.arguments?.getString("quantity")?.toIntOrNull() ?: 1,
                sizes = backStack.arguments?.getString("size") ?: "",
                colors = backStack.arguments?.getString("color") ?: ""
            )
            BuyNowCheckoutScreen(navController = navController, cartItem = item)
        }

        composable("resetPassword/{code}") { backStack ->
            val code = backStack.arguments?.getString("code") ?: ""
            ResetPasswordScreen(navController, code)
        }

        composable("product_detail/{productId}") { backStack ->
            val productId = backStack.arguments?.getString("productId") ?: ""
            ProductDetailScreen(productId = productId, navController = navController)
        }



        composable("main") { MainScreen(navController) }
        composable("home") { MainScreen(navController) }
        composable("edit_profile") { EditProfileScreen(navController) }
        composable("profile") { ProfileScreen(navController) }
        composable("my_orders") {

            MyOrdersScreen(
                navController = navController,
                cartController = cartController
            )
        }
        composable("favorite") { FavoriteScreen() }
        composable(
            "review/{productId}"
        ) { backStack ->

            val productId =
                backStack.arguments
                    ?.getString("productId")
                    ?: ""

            ProductDetailScreen(
                productId = productId,
                navController = navController
            )
        }
    }
}
