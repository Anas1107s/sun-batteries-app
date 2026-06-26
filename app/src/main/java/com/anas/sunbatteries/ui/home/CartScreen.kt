package com.anas.sunbatteries.ui.home

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anas.sunbatteries.data.local.UserEntity
import com.anas.sunbatteries.data.model.CartItem
import com.anas.sunbatteries.data.model.Product
import com.anas.sunbatteries.ui.auth.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    onBackClick: () -> Unit,
    solarGold: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cartItems by homeViewModel.cartItems.collectAsState()
    val localUser by authViewModel.localUser.collectAsState()
    
    var showAddAddress by remember { mutableStateOf(false) }
    var showPaymentScreen by remember { mutableStateOf(false) }

    val totalPrice = cartItems.sumOf { it.product.price * it.quantity }
    val totalQty = cartItems.sumOf { it.quantity }
    val currentAddress = localUser?.address
    val addressIsPresent = !currentAddress.isNullOrBlank() && currentAddress != "Retrieved on Login"

    val buttonBrush = Brush.horizontalGradient(
        colors = listOf(solarGold, Color(0xFFFF6D00))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 86.dp) // space for sticky bottom checkout sheet
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Store",
                        tint = solarGold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Shopping Cart",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Top Delivering Address Panel

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(
                        1.dp, 
                        if (addressIsPresent) Color.White.copy(alpha = 0.05f) else solarGold.copy(alpha = 0.25f), 
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (addressIsPresent) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (addressIsPresent) Color.White.copy(alpha = 0.05f) else solarGold.copy(alpha = 0.1f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Address Location",
                            tint = if (addressIsPresent) solarGold else Color(0xFFFF6D00),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (addressIsPresent) "DELIVERING TO" else "DELIVERY ADDRESS REQUIRED",
                            color = if (addressIsPresent) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else solarGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (addressIsPresent) {
                                "${localUser?.name ?: "User"}\n$currentAddress"
                            } else {
                                "Please add a delivery address to complete your checkout."
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (addressIsPresent) {
                        IconButton(
                            onClick = { showAddAddress = true },
                            modifier = Modifier
                                .size(36.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Address",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = { showAddAddress = true },
                            colors = ButtonDefaults.buttonColors(containerColor = solarGold),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "ADD",
                                color = Color(0xFF121212),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Scrollable Items Section
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Empty Cart",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Your Cart is Empty",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Browse our high efficiency solar batteries & filters to add items.",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onBackClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, solarGold),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text(
                                text = "Continue Shopping",
                                color = solarGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems, key = { it.product.id }) { item ->
                        CartProductRow(
                            item = item,
                            solarGold = solarGold,
                            onQuantityChange = { qty ->
                                homeViewModel.updateCartQuantity(item.product, qty)
                            }
                        )
                    }
                }
            }
        }

        // Sticky Bottom Sheet
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Total calculation amount display (1/3 width)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TOTAL AMOUNT ($totalQty ${if (totalQty == 1) "item" else "items"})",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%,.2f", totalPrice)}",
                        color = solarGold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Proceed to pay button (2/3 width)
                val checkoutEnabled = cartItems.isNotEmpty() && addressIsPresent
                Button(
                    onClick = {
                        showPaymentScreen = true
                    },
                    enabled = checkoutEnabled,
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.White.copy(alpha = 0.05f)
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (checkoutEnabled) buttonBrush else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PROCEED TO PAY",
                            color = if (checkoutEnabled) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Overlay Slide-up Screen / Bottom Sheet for Address Add/Edit

        // UPI Payment full-screen overlay
        AnimatedVisibility(
            visible = showPaymentScreen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit  = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            UpiPaymentScreen(
                cartItems     = cartItems,
                totalAmount   = totalPrice,
                localUser     = localUser,
                solarGold     = solarGold,
                onPaymentSuccess = {
                    homeViewModel.clearCart()
                    showPaymentScreen = false
                    onBackClick()
                },
                onDismiss = { showPaymentScreen = false }
            )
        }
        if (showAddAddress) {
            AddAddressScreen(
                existingUser = localUser,
                onDismiss = { showAddAddress = false },
                onSave = { name, phone, address ->
                    authViewModel.saveUserProfileAddress(
                        name = name,
                        email = localUser?.email ?: "guest@example.com",
                        phone = phone,
                        address = address
                    )
                    showAddAddress = false
                },
                solarGold = solarGold
            )
        }
    }
}

@Composable
fun CartProductRow(
    item: CartItem,
    solarGold: Color,
    onQuantityChange: (Int) -> Unit
) {
    val atStockLimit = item.quantity >= item.product.stock

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Base64Image(
                base64Str = item.product.image,
                contentDescription = item.product.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.product.category,
                    color = solarGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.product.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹${String.format(Locale.getDefault(), "%,.2f", item.product.price)}",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                // Show stock limit warning when at max
                if (atStockLimit) {
                    Text(
                        text = "Max stock reached (${item.product.stock} available)",
                        color = Color(0xFFFF6B6B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Quantity adjusters
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                // Minus button
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))
                        .clickable { onQuantityChange(item.quantity - 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "—",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "${item.quantity}",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.widthIn(min = 16.dp),
                    textAlign = TextAlign.Center
                )

                // Plus button — capped at product.stock
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (atStockLimit) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                        )
                        .clickable(enabled = !atStockLimit) {
                            onQuantityChange(item.quantity + 1)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase quantity",
                        tint = if (atStockLimit) Color.White.copy(alpha = 0.2f) else solarGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAddressScreen(
    existingUser: UserEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, address: String) -> Unit,
    solarGold: Color
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var name by remember { mutableStateOf(existingUser?.name ?: "") }
    var phone by remember { mutableStateOf(existingUser?.phoneNumber?.replace("Retrieved on Login", "") ?: "") }
    var address by remember { mutableStateOf(existingUser?.address?.replace("Retrieved on Login", "") ?: "") }
    
    var isLocating by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable(enabled = true, onClick = onDismiss) // Click outside to dismiss
    ) {
        // Form Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {} // block click propagation
                .border(
                    1.dp, 
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), 
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Top drag/indicator bar & title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Delivery Details",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Address Panel",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Input Field: Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Receiver Name", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                    placeholder = { Text("e.g. John Doe", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = solarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Input Field: Phone
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                    placeholder = { Text("e.g. 9876543210", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = solarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Input Field: Address with Current Location button
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Complete Address", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
                    placeholder = { Text("Flat/House No., Street Name, Area, City, Pin", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = solarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor   = MaterialTheme.colorScheme.onSurface
                    ),
                    trailingIcon = {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = solarGold,
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(
                                onClick = {
                                    isLocating = true
                                    coroutineScope.launch {
                                        delay(1200) // simulate GPS search delay
                                        address = "456 Energy Park, Sector 5, Bengaluru, Karnataka, 560001"
                                        isLocating = false
                                        Toast.makeText(context, "📍 Current location fetched!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Get GPS Location",
                                    tint = solarGold
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Button
                val canSubmit = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()
                Button(
                    onClick = {
                        onSave(name.trim(), phone.trim(), address.trim())
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = solarGold,
                        disabledContainerColor = Color.White.copy(alpha = 0.05f)
                    )
                ) {
                    Text(
                        text = "SAVE & CONTINUE",
                        color = if (canSubmit) Color(0xFF121212) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    val context = LocalContext.current
    val dbHelper = remember { com.anas.sunbatteries.data.local.LocalDatabaseHelper(context) }
    val authViewModel = remember { AuthViewModel(dbHelper) }
    val homeViewModel = remember {
        HomeViewModel(dbHelper).apply {
            addProductToCart(
                Product(
                    id = "p1",
                    name = "SunMax 150Ah Tubular Battery",
                    description = "Heavy-duty deep cycle tubular battery.",
                    price = 15499.0,
                    properties = "12V, C10, Warranty: 60M",
                    stock = 15,
                    category = "Battery",
                    image = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"
                )
            )
        }
    }

    com.anas.sunbatteries.ui.theme.SunBatteriesTheme {
        CartScreen(
            authViewModel = authViewModel,
            homeViewModel = homeViewModel,
            onBackClick = {},
            solarGold = Color(0xFFFFB300)
        )
    }
}
