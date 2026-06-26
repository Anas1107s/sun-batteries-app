package com.anas.sunbatteries.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.anas.sunbatteries.data.local.LocalDatabaseHelper
import com.anas.sunbatteries.data.model.Product
import com.anas.sunbatteries.data.model.SystemLog
import com.anas.sunbatteries.data.model.CartItem
import com.anas.sunbatteries.data.model.Order
import com.anas.sunbatteries.data.model.OrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Offer(
    val id: String = "",
    val image: String = "",
    val title: String = ""
)

data class Enquiry(
    val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val type: String = "", // "Complaint" | "Enquiry"
    val subject: String = "",
    val message: String = "",
    val audio: String = "",
    val status: String = "Pending", // "Pending" | "In Progress" | "Resolved"
    val timestamp: Long = 0
)

class HomeViewModel(private val dbHelper: LocalDatabaseHelper) : ViewModel() {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        null
    }
    
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    private val _recentlyViewed = MutableStateFlow<List<Product>>(emptyList())
    val recentlyViewed: StateFlow<List<Product>> = _recentlyViewed.asStateFlow()

    private val _userEnquiries = MutableStateFlow<List<Enquiry>>(emptyList())
    val userEnquiries: StateFlow<List<Enquiry>> = _userEnquiries.asStateFlow()

    private val _userOrders = MutableStateFlow<List<Order>>(emptyList())
    val userOrders: StateFlow<List<Order>> = _userOrders.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _systemLogs = MutableStateFlow<List<SystemLog>>(emptyList())
    val systemLogs: StateFlow<List<SystemLog>> = _systemLogs.asStateFlow()

    val searchQuery = MutableStateFlow("")

    fun addProductToCart(product: Product) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val item = currentList[index]
            // Don't exceed available stock
            if (item.quantity < product.stock) {
                currentList[index] = item.copy(quantity = item.quantity + 1)
            }
        } else {
            if (product.stock > 0) {
                currentList.add(CartItem(product, 1))
            }
        }
        _cartItems.value = currentList
    }

    fun removeProductFromCart(product: Product) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val item = currentList[index]
            if (item.quantity > 1) {
                currentList[index] = item.copy(quantity = item.quantity - 1)
            } else {
                currentList.removeAt(index)
            }
        }
        _cartItems.value = currentList
    }

    fun updateCartQuantity(product: Product, quantity: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            if (quantity > 0) {
                currentList[index] = currentList[index].copy(quantity = quantity)
            } else {
                currentList.removeAt(index)
            }
        }
        _cartItems.value = currentList
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    init {
        if (firestore == null) {
            loadMockDataForPreview()
        } else {
            listenToProducts()
            listenToOffers()
            listenToUserEnquiries()
            listenToUserOrders()
            listenToSystemLogs()
        }
        loadRecentlyViewed()
    }

    private fun loadMockDataForPreview() {
        // Set sample mock products so preview is fully populated
        _products.value = listOf(
            Product("p1", "SunMax 150Ah Tubular Battery", "Heavy-duty deep cycle tubular battery.", 15499.0, "12V, C10, Warranty: 60M", 15, "Battery", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
            Product("p2", "VoltSync 1100VA Inverter", "Smart pure sine wave UPS.", 8299.0, "1100VA, 12V DC Input", 12, "Inverter", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEU6gvr///9729VzAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
            Product("p3", "LithiumCell 2.5kWh Storage Wall", "Next-gen Lithium Iron Phosphate (LiFePO4).", 68000.0, "25.6V, 100Ah, 4000+ Cycles", 4, "Li-ion Batteries", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVwyIE///96U1g8AAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
            Product("p4", "AquaPure Copper Purifier", "Advanced 7-stage water purifier.", 12499.0, "8L, RO+UV+UF, TDS Controller", 8, "Water Filters", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVyuZD///9e4l+sAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
            Product("p5", "SolarGrid 400W Monocrystalline Panel", "High efficiency monocrystalline PERC panels.", 16500.0, "400W Peak, Open Circuit: 48.9V", 20, "Solar", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVjaJH///8b9iUuAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC")
        )

        // Set sample mock offers
        _offers.value = listOf(
            Offer("o1", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC", "Mega Monsoon Sale: 20% Off Batteries!"),
            Offer("o2", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVjaJH///8b9iUuAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC", "Go Solar Today: Free Installation on Li-ion Wall!")
        )

        // Set sample mock user enquiries
        _userEnquiries.value = listOf(
            Enquiry("e1", "preview_uid", "John Doe", "john.doe@example.com", "Complaint", "Inverter making buzzing noise", "I purchased the VoltSync 1100VA inverter yesterday. When it switches to battery mode, it makes a loud high-pitched buzzing noise. Please advise.", "", "Pending", System.currentTimeMillis() - 3600000 * 2),
            Enquiry("e2", "preview_uid", "John Doe", "john.doe@example.com", "Enquiry", "Quotation for 3kW Solar Panel Grid", "I want to install a full solar grid on my rooftop. Please send me a quote for the 400W Monocrystalline panels.", "", "In Progress", System.currentTimeMillis() - 3600000 * 5)
        )

        _systemLogs.value = listOf(
            SystemLog("l1", "Product Added", "Added: SunMax 150Ah Tubular Battery", "product_add", System.currentTimeMillis() - 60000 * 5),
            SystemLog("l2", "Promo Banner Added", "Added banner: Monsoon Offer", "offer_add", System.currentTimeMillis() - 60000 * 30),
            SystemLog("l3", "User Account Deleted by Admin", "Deleted: John Doe (john.doe@example.com)", "user_delete", System.currentTimeMillis() - 3600000 * 3)
        )

        // Set sample mock orders
        _userOrders.value = listOf(
            Order(
                orderId = "ORD123456789",
                txnId = "TXN987654321",
                uid = "preview_uid",
                userName = "John Doe",
                userEmail = "john.doe@example.com",
                userPhone = "9876543210",
                deliveryAddr = "123, Solar Avenue, Bangalore - 560001",
                items = listOf(
                    OrderItem("p1", "SunMax 150Ah Tubular Battery", 15499.0, 1, 15499.0),
                    OrderItem("p2", "VoltSync 1100VA Inverter", 8299.0, 1, 8299.0)
                ),
                totalAmount = 23798.0,
                paymentMode = "UPI",
                status = "Packed",
                timestamp = System.currentTimeMillis() - 86400000 // 1 day ago
            )
        )
    }


    private fun listenToProducts() {
        val store = firestore ?: return
        store.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val prod = doc.toObject(Product::class.java)
                        prod?.copy(id = doc.id)
                    }
                    _products.value = list
                }
            }
    }

    private fun listenToOffers() {
        val store = firestore ?: return
        store.collection("offers")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val offer = doc.toObject(Offer::class.java)
                        offer?.copy(id = doc.id)
                    }
                    _offers.value = list
                }
            }
    }

    private fun listenToUserEnquiries() {
        val currentUser = auth?.currentUser ?: return
        val store = firestore ?: return
        store.collection("enquiries")
            .whereEqualTo("uid", currentUser.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val enq = doc.toObject(Enquiry::class.java)
                        enq?.copy(id = doc.id)
                    }
                    _userEnquiries.value = list
                }
            }
    }

    private fun listenToUserOrders() {
        val currentUser = auth?.currentUser ?: return
        val store = firestore ?: return
        store.collection("orders")
            .whereEqualTo("uid", currentUser.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val order = doc.toObject(Order::class.java)
                        order?.copy(orderId = doc.id)
                    }
                    _userOrders.value = list
                }
            }
    }

    private fun listenToSystemLogs() {
        val store = firestore ?: return
        store.collection("system_logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val log = doc.toObject(SystemLog::class.java)
                        log?.copy(id = doc.id)
                    }
                    _systemLogs.value = list
                }
            }
    }

    fun loadRecentlyViewed() {
        _recentlyViewed.value = dbHelper.getRecentlyViewed()
    }

    fun addProductToRecentlyViewed(product: Product) {
        dbHelper.insertRecentlyViewed(product)
        loadRecentlyViewed()
    }

    fun submitEnquiry(
        type: String,
        subject: String,
        message: String,
        audio: String? = null,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val currentUser = auth?.currentUser
        if (currentUser == null) {
            onFailure("User is not authenticated.")
            return
        }

        val store = firestore
        if (store == null) {
            onFailure("Firestore database is not initialized.")
            return
        }

        val finalSubject = if (subject.isBlank() && !audio.isNullOrBlank()) {
            "Voice $type"
        } else {
            subject.trim()
        }

        val finalMessage = if (message.isBlank() && !audio.isNullOrBlank()) {
            "Audio recording attached."
        } else {
            message.trim()
        }

        if (audio.isNullOrBlank() && (finalSubject.isBlank() || finalMessage.isBlank())) {
            onFailure("Subject and message cannot be empty.")
            return
        }

        val enquiryMap = hashMapOf(
            "uid" to currentUser.uid,
            "userName" to (currentUser.displayName ?: "User"),
            "userEmail" to (currentUser.email ?: ""),
            "type" to type,
            "subject" to finalSubject,
            "message" to finalMessage,
            "audio" to (audio ?: ""),
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        store.collection("enquiries").add(enquiryMap)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onFailure(e.localizedMessage ?: "Failed to submit request.")
            }
    }
}

class HomeViewModelFactory(private val dbHelper: LocalDatabaseHelper) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(dbHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
