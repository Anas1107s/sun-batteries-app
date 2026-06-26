package com.anas.sunbatteries.data.model

data class OrderItem(
    val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val subtotal: Double = 0.0
)

data class Order(
    val orderId: String = "",
    val txnId: String = "",
    val uid: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val deliveryAddr: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val paymentMode: String = "UPI",
    val status: String = "Confirmed", // "Confirmed" | "Packed" | "Dispatched" | "Delivered"
    val timestamp: Long = 0
)
