package com.example.ck_fashionshopadmin.controller

import com.example.ck_fashionshopadmin.model.CartItem
import com.example.ck_fashionshopadmin.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartController {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _selectedCartItems =
        MutableStateFlow<List<CartItem>>(emptyList())

    val selectedCartItems: StateFlow<List<CartItem>> =
        _selectedCartItems.asStateFlow()
    // ================= LISTEN CART =================
    fun listenToUserCart(
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        _isLoading.value = true
        val userId = auth.currentUser?.uid
            ?: return

        db.collection("carts")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    _isLoading.value = false
                    onError(error.message ?: "Error fetching cart")
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        CartItem(
                            id = doc.id,

                            // ✅ FIX: dùng Long
                            productId = doc.getLong("productId") ?: 0L,

                            productName = doc.getString("productName") ?: "",
                            productImage = doc.getString("productImage") ?: "",
                            productPrice = doc.getDouble("productPrice") ?: 0.0,
                            productBrand = doc.getString("productBrand") ?: "",
                            quantity = doc.getLong("quantity")?.toInt() ?: 1,
                            sizes = doc.getString("size") ?: "",
                            colors = doc.getString("color") ?: "",
                            userId = doc.getString("userId") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                _cartItems.value = items.sortedByDescending { it.id }
                _isLoading.value = false
                onSuccess()
            }
    }
    fun setSelectedCartItems(items: List<CartItem>) {
        _selectedCartItems.value = items
    }
    // ================= ADD TO CART =================
    fun addToCart(
        product: Product,
        quantity: Int,
        size: String,
        color: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {

        val userId = auth.currentUser?.uid ?: "guest"

        // ✅ FIX: so sánh Long
        val existingItem = _cartItems.value.find {
            it.productId == product.id && it.sizes == size && it.colors == color
        }

        if (existingItem != null) {
            updateCartItemQuantity(
                existingItem.id,
                existingItem.quantity + quantity,
                onSuccess,
                onError
            )
            return
        }

        val cartItem = hashMapOf(
            "id" to "",
            // ✅ FIX: lưu Long vào Firestore
            "productId" to product.id,

            "productName" to product.name,
            "productImage" to product.images.firstOrNull().orEmpty(),
            "productPrice" to product.price,
            "productBrand" to product.brand,
            "quantity" to quantity,
            "size" to size,
            "color" to color,
            "userId" to userId
        )

        db.collection("carts")
            .add(cartItem)
            .addOnSuccessListener { doc ->
                db.collection("carts").document(doc.id)
                    .update("id", doc.id)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(it.message ?: "Error updating cart item")
                    }
            }
            .addOnFailureListener {
                onError(it.message ?: "Error adding to cart")
            }
    }
/////////////////////////////////////////////////////////
// BUY AGAIN
/////////////////////////////////////////////////////////

    fun addOrderItemToCart(
        item: CartItem,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {

        val product = Product(

            id = item.productId,

            name = item.productName,

            price = item.productPrice,

            brand = item.productBrand,

            images = listOf(item.productImage)
        )

        addToCart(

            product = product,

            quantity = 1,

            size = item.sizes,

            color = item.colors,

            onSuccess = onSuccess,

            onError = onError
        )
    }
    // ================= UPDATE =================
    fun updateCartItemQuantity(
        itemId: String,
        newQuantity: Int,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {

        if (newQuantity <= 0) {
            removeCartItem(itemId, onSuccess, onError)
            return
        }

        db.collection("carts").document(itemId)
            .update("quantity", newQuantity)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error updating quantity")
            }
    }

    // ================= DELETE =================
    fun removeCartItem(
        itemId: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        db.collection("carts").document(itemId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error removing item")
            }
    }

    // ================= TOTAL =================
    fun getCartTotal(): Double {
        return _cartItems.value.sumOf {
            it.productPrice * it.quantity
        }
    }

    // ================= CLEAR =================
    fun clearCart(
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val userId = auth.currentUser?.uid ?: "guest"

        if (userId == "guest") {
            onError("Please login")
            return
        }

        db.collection("carts")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->

                val batch = db.batch()

                documents.forEach {
                    batch.delete(it.reference)
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(it.message ?: "Error clearing cart")
                    }
            }
            .addOnFailureListener {
                onError(it.message ?: "Error fetching cart")
            }
    }
}