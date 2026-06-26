package com.anas.sunbatteries.ui.home

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anas.sunbatteries.data.model.CartItem
import com.anas.sunbatteries.data.model.Order
import com.anas.sunbatteries.data.model.OrderItem
import com.anas.sunbatteries.data.local.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

// ─── Your UPI receiving ID ──────────────────────────────────────────────────
// Replace with your real UPI ID (e.g. yourname@upi or yourname@okaxis)
private const val MERCHANT_UPI_ID = "anasss1107@okaxis"
private const val MERCHANT_NAME   = "Sun Batteries"

// ────────────────────────────────────────────────────────────────────────────

enum class PaymentState { IDLE, PROCESSING, SUCCESS, FAILURE }

@Composable
fun UpiPaymentScreen(
    cartItems: List<CartItem>,
    totalAmount: Double,
    localUser: UserEntity?,
    solarGold: Color,
    onPaymentSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var paymentState by remember { mutableStateOf(PaymentState.IDLE) }
    var orderId by remember { mutableStateOf("") }
    var txnIdState by remember { mutableStateOf("") }

    val buttonBrush = Brush.horizontalGradient(listOf(solarGold, Color(0xFFFF6D00)))

    // UPI Intent launcher — receives result when user returns from UPI app
    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val status = data?.getStringExtra("Status")
            ?: data?.getStringExtra("response")
            ?: ""

        if (result.resultCode == Activity.RESULT_OK &&
            (status.contains("SUCCESS", ignoreCase = true) ||
             status.contains("APPROVED", ignoreCase = true))
        ) {
            val txnId = data?.getStringExtra("txnId") ?: "TXN${System.currentTimeMillis()}"
            txnIdState = txnId
            saveOrderToFirestore(
                cartItems     = cartItems,
                totalAmount   = totalAmount,
                localUser     = localUser,
                orderId       = orderId,
                txnId         = txnId
            )
            paymentState = PaymentState.SUCCESS
        } else if (result.resultCode == Activity.RESULT_CANCELED ||
                   status.contains("FAIL", ignoreCase = true) ||
                   status.contains("FAILURE", ignoreCase = true)
        ) {
            paymentState = PaymentState.FAILURE
        } else {
            // Ambiguous — treat as failure and let user retry
            paymentState = PaymentState.FAILURE
        }
    }

    // Wrapping surface
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = paymentState,
            transitionSpec = {
                fadeIn(tween(300)) togetherWith fadeOut(tween(200))
            },
            label = "payment_state"
        ) { state ->
            when (state) {
                PaymentState.IDLE, PaymentState.FAILURE -> {
                    PaymentIdleContent(
                        totalAmount  = totalAmount,
                        cartItems    = cartItems,
                        localUser    = localUser,
                        solarGold    = solarGold,
                        buttonBrush  = buttonBrush,
                        isFailure    = state == PaymentState.FAILURE,
                        onDismiss    = onDismiss,
                        onPayWithUpi = {
                            val newOrderId = "ORD${System.currentTimeMillis()}"
                            orderId = newOrderId

                            val upiUri = Uri.Builder()
                                .scheme("upi")
                                .authority("pay")
                                .appendQueryParameter("pa", MERCHANT_UPI_ID)
                                .appendQueryParameter("pn", MERCHANT_NAME)
                                .appendQueryParameter("am", String.format(Locale.US, "%.2f", totalAmount))
                                .appendQueryParameter("cu", "INR")
                                .appendQueryParameter("tn", "Order $newOrderId - Sun Batteries")
                                .appendQueryParameter("tr", newOrderId)
                                .build()

                            val intent = Intent(Intent.ACTION_VIEW, upiUri)

                            // Just launch — Android shows its own chooser.
                            // Catch ActivityNotFoundException if truly no UPI app exists.
                            paymentState = PaymentState.PROCESSING
                            try {
                                upiLauncher.launch(
                                    Intent.createChooser(intent, "Pay with UPI")
                                )
                            } catch (e: ActivityNotFoundException) {
                                paymentState = PaymentState.IDLE
                                Toast.makeText(
                                    context,
                                    "No UPI app found. Please install GPay, PhonePe, or Paytm.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }

                PaymentState.PROCESSING -> {
                    ProcessingContent(solarGold = solarGold)
                }

                PaymentState.SUCCESS -> {
                    val orderItems = cartItems.map { item ->
                        OrderItem(
                            productId = item.product.id,
                            name = item.product.name,
                            price = item.product.price,
                            quantity = item.quantity,
                            subtotal = item.product.price * item.quantity
                        )
                    }
                    val currentOrder = Order(
                        orderId = orderId,
                        txnId = txnIdState,
                        uid = localUser?.uid ?: "guest",
                        userName = localUser?.name ?: "Guest",
                        userEmail = localUser?.email ?: "",
                        userPhone = localUser?.phoneNumber ?: "",
                        deliveryAddr = localUser?.address ?: "",
                        items = orderItems,
                        totalAmount = totalAmount,
                        paymentMode = "UPI",
                        status = "Confirmed",
                        timestamp = System.currentTimeMillis()
                    )
                    OrderSummaryScreen(
                        order = currentOrder,
                        solarGold = solarGold,
                        onBackClick = onPaymentSuccess,
                        showBackButton = false,
                        actionButtonText = "Continue Shopping",
                        onActionButtonClick = onPaymentSuccess
                    )
                }
            }
        }
    }
}

// ─── Idle / Failure content ──────────────────────────────────────────────────

@Composable
private fun PaymentIdleContent(
    totalAmount: Double,
    cartItems: List<CartItem>,
    localUser: UserEntity?,
    solarGold: Color,
    buttonBrush: Brush,
    isFailure: Boolean,
    onDismiss: () -> Unit,
    onPayWithUpi: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Checkout",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Back", tint = Color.White.copy(0.6f))
            }
        }

        Spacer(Modifier.height(24.dp))

        // Failure banner
        AnimatedVisibility(visible = isFailure) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                    .border(1.dp, Color(0xFFEF4444).copy(0.3f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "⚠️  Payment was not completed. Please try again.",
                    color = Color(0xFFEF4444),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (isFailure) Spacer(Modifier.height(16.dp))

        // Order summary card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF1E1E1E),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "Order Summary",
                    color = Color.White.copy(0.5f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(12.dp))

                cartItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.product.name} × ${item.quantity}",
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        Text(
                            text = "₹${String.format(Locale.getDefault(), "%,.2f", item.product.price * item.quantity)}",
                            color = Color.White.copy(0.7f),
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(0.06f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Payable", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%,.2f", totalAmount)}",
                        color = solarGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Delivery address
        localUser?.address?.let { addr ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1E1E1E),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Delivering to", color = Color.White.copy(0.45f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(localUser.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(addr, color = Color.White.copy(0.6f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Payment method label
        Text(
            text = "SELECT PAYMENT METHOD",
            color = Color.White.copy(0.4f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        // UPI option tile
        UpiOptionTile(solarGold = solarGold, onClick = onPayWithUpi)

        Spacer(Modifier.weight(1f))

        // Pay now button
        Button(
            onClick = onPayWithUpi,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(buttonBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PAY ₹${String.format(Locale.getDefault(), "%,.2f", totalAmount)}",
                    color = Color(0xFF121212),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "🔒  Secured by UPI · 256-bit encrypted",
            color = Color.White.copy(0.3f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ─── UPI app tile ────────────────────────────────────────────────────────────

@Composable
private fun UpiOptionTile(solarGold: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E1E))
            .border(1.dp, solarGold.copy(0.35f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // UPI logo placeholder
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A237E)),
                contentAlignment = Alignment.Center
            ) {
                Text("UPI", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
            Column {
                Text("UPI Payment", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("GPay · PhonePe · Paytm · any UPI app", color = Color.White.copy(0.45f), fontSize = 11.sp)
            }
        }
        // Selected indicator
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(solarGold),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF121212))
            )
        }
    }
}

// ─── Processing spinner ──────────────────────────────────────────────────────

@Composable
private fun ProcessingContent(solarGold: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(color = solarGold, strokeWidth = 3.dp, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(24.dp))
        Text("Waiting for payment...", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Complete the payment in your UPI app", color = Color.White.copy(0.5f), fontSize = 13.sp)
    }
}

// ─── Save order to Firestore ─────────────────────────────────────────────────

private fun saveOrderToFirestore(
    cartItems: List<CartItem>,
    totalAmount: Double,
    localUser: UserEntity?,
    orderId: String,
    txnId: String
) {
    val firestore = try { FirebaseFirestore.getInstance() } catch (e: Exception) { return }
    val uid = try { FirebaseAuth.getInstance().currentUser?.uid ?: "guest" } catch (e: Exception) { "guest" }

    val orderItems = cartItems.map { item ->
        mapOf(
            "productId"   to item.product.id,
            "name"        to item.product.name,
            "price"       to item.product.price,
            "quantity"    to item.quantity,
            "subtotal"    to item.product.price * item.quantity
        )
    }

    val orderDoc = hashMapOf(
        "orderId"      to orderId,
        "txnId"        to txnId,
        "uid"          to uid,
        "userName"     to (localUser?.name ?: "Guest"),
        "userEmail"    to (localUser?.email ?: ""),
        "userPhone"    to (localUser?.phoneNumber ?: ""),
        "deliveryAddr" to (localUser?.address ?: ""),
        "items"        to orderItems,
        "totalAmount"  to totalAmount,
        "paymentMode"  to "UPI",
        "status"       to "Confirmed",
        "timestamp"    to System.currentTimeMillis()
    )

    firestore.collection("orders").document(orderId).set(orderDoc)
}
