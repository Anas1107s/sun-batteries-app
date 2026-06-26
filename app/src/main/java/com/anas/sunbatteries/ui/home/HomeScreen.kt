package com.anas.sunbatteries.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anas.sunbatteries.ui.auth.AuthViewModel
import com.anas.sunbatteries.data.model.Product
import com.anas.sunbatteries.data.model.Order
import com.anas.sunbatteries.ui.theme.AppTheme
import com.anas.sunbatteries.ui.theme.ThemePreference

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    userDisplayName: String?,
    userEmail: String?,
    userUid: String,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var showCart by remember { mutableStateOf(false) }
    var trackedOrder by remember { mutableStateOf<Order?>(null) }
    var showOrdersList by remember { mutableStateOf(false) }

    androidx.activity.compose.BackHandler(enabled = trackedOrder != null) {
        trackedOrder = null
    }

    androidx.activity.compose.BackHandler(enabled = showOrdersList && trackedOrder == null) {
        showOrdersList = false
    }

    androidx.activity.compose.BackHandler(enabled = selectedTab != 0 && selectedProduct == null && !showCart && !showOrdersList && trackedOrder == null) {
        selectedTab = 0
    }

    val solarGold   = Color(0xFFFFB300)
    val solarOrange  = Color(0xFFFF6D00)

    val isDark = when (ThemePreference.current) {
        AppTheme.DARK   -> true
        AppTheme.LIGHT  -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(colors = listOf(Color(0xFF2D1F10), Color(0xFF121212)))
    } else {
        Brush.verticalGradient(colors = listOf(Color(0xFFFFF3E0), Color(0xFFF8F4EE)))
    }
    val navBarColor       = MaterialTheme.colorScheme.surface
    val navUnselected     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    val navSelectedIcon   = if (isDark) Color(0xFF121212) else Color.White

    Scaffold(
        bottomBar = {
            if (selectedProduct == null && !showCart && !showOrdersList && trackedOrder == null) {
                NavigationBar(
                containerColor = navBarColor,
                contentColor = solarGold
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIcon,
                        selectedTextColor = solarGold,
                        indicatorColor    = solarGold,
                        unselectedIconColor = navUnselected,
                        unselectedTextColor = navUnselected
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; selectedCategoryFilter = "All" },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Categories") },
                    label = { Text("Categories", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIcon,
                        selectedTextColor = solarGold,
                        indicatorColor    = solarGold,
                        unselectedIconColor = navUnselected,
                        unselectedTextColor = navUnselected
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Messages") },
                    label = { Text("Messages", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIcon,
                        selectedTextColor = solarGold,
                        indicatorColor    = solarGold,
                        unselectedIconColor = navUnselected,
                        unselectedTextColor = navUnselected
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Email, contentDescription = "Support") },
                    label = { Text("Support", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIcon,
                        selectedTextColor = solarGold,
                        indicatorColor    = solarGold,
                        unselectedIconColor = navUnselected,
                        unselectedTextColor = navUnselected
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                    label = { Text("Account", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = navSelectedIcon,
                        selectedTextColor = solarGold,
                        indicatorColor    = solarGold,
                        unselectedIconColor = navUnselected,
                        unselectedTextColor = navUnselected
                    )
                )
            }
          }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            if (trackedOrder != null) {
                OrderSummaryScreen(
                    order = trackedOrder!!,
                    solarGold = solarGold,
                    onBackClick = { trackedOrder = null }
                )
            } else if (showOrdersList) {
                val orders by homeViewModel.userOrders.collectAsState()
                OrdersListScreen(
                    orders = orders,
                    solarGold = solarGold,
                    onBackClick = { showOrdersList = false },
                    onOrderClick = { trackedOrder = it }
                )
            } else if (showCart) {
                androidx.activity.compose.BackHandler {
                    showCart = false
                }
                CartScreen(
                    authViewModel = authViewModel,
                    homeViewModel = homeViewModel,
                    onBackClick = { showCart = false },
                    solarGold = solarGold
                )
            } else if (selectedProduct != null) {
                androidx.activity.compose.BackHandler {
                    selectedProduct = null
                }
                val cartItems by homeViewModel.cartItems.collectAsState()
                val cartItem = cartItems.find { it.product.id == selectedProduct!!.id }
                val isAlreadyInCart = cartItem != null
                val cartQuantity = cartItem?.quantity ?: 0
                ProductDetailsScreen(
                    product = selectedProduct!!,
                    onBackClick = { selectedProduct = null },
                    solarGold = solarGold,
                    isAlreadyInCart = isAlreadyInCart,
                    cartQuantity = cartQuantity,
                    onAddToCartClick = { homeViewModel.addProductToCart(selectedProduct!!) },
                    onIncreaseQuantityClick = { homeViewModel.addProductToCart(selectedProduct!!) },
                    onGoToCartClick = {
                        selectedProduct = null
                        showCart = true
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> HomeContent(
                        viewModel = homeViewModel,
                        solarGold = solarGold,
                        onCategoryClick = { category ->
                            selectedCategoryFilter = category
                            selectedTab = 1
                        },
                        onProductClick = { selectedProduct = it },
                        onCartClick = { showCart = true }
                    )
                    1 -> {
                        androidx.activity.compose.BackHandler(enabled = selectedCategoryFilter != "All") {
                            selectedCategoryFilter = "All"
                        }
                        CategoriesContent(
                            viewModel = homeViewModel,
                            selectedCategory = selectedCategoryFilter,
                            onCategorySelect = { selectedCategoryFilter = it },
                            solarGold = solarGold,
                            onProductClick = { selectedProduct = it }
                        )
                    }
                    2 -> MessagesContent(
                        viewModel = homeViewModel,
                        solarGold = solarGold
                    )
                    3 -> SupportContent(
                        viewModel = homeViewModel,
                        solarGold = solarGold,
                        isGuest = (userUid == "guest_uid"),
                        onLoginClick = { authViewModel.signOut() }
                    )
                    4 -> AccountContent(
                        authViewModel = authViewModel,
                        userDisplayName = userDisplayName,
                        userEmail = userEmail,
                        userUid = userUid,
                        solarGold = solarGold,
                        buttonBrush = Brush.horizontalGradient(listOf(solarGold, solarOrange)),
                        onTrackOrdersClick = { showOrdersList = true }
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dbHelper = com.anas.sunbatteries.data.local.LocalDatabaseHelper(context)
    val authViewModel = com.anas.sunbatteries.ui.auth.AuthViewModel(dbHelper)
    val homeViewModel = HomeViewModel(dbHelper)
    com.anas.sunbatteries.ui.theme.SunBatteriesTheme {
        HomeScreen(
            authViewModel = authViewModel,
            homeViewModel = homeViewModel,
            userDisplayName = "John Doe",
            userEmail = "john.doe@example.com",
            userUid = "preview_uid"
        )
    }
}
