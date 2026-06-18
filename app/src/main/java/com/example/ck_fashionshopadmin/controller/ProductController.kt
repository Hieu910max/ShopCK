package com.example.ck_fashionshopadmin.controller
import androidx.compose.runtime.mutableStateListOf
import com.example.ck_fashionshopadmin.model.Product
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import com.example.ck_fashionshopadmin.model.Review

class ProductController {

    private val db = FirebaseFirestore.getInstance()
    private val _products = mutableStateListOf<Product>()
    val products: List<Product> get() = _products

    fun getProducts(
        onSuccess: (List<Product>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("products")
            .get()
            .addOnSuccessListener { result ->
                val list = mutableListOf<Product>()
                for (doc in result) {
                    val product = doc.toObject(Product::class.java)
                    product.docId = doc.id // 🔥 Gán ID thực của Firestore
                    list.add(product)
                }
                onSuccess(list)
            }
            .addOnFailureListener {
                onError(it.message ?: "Lỗi load data")
            }
    }

    fun listenProducts(
        onChange: (List<Product>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection("products")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    onError(error.message ?: "Lỗi")
                    return@addSnapshotListener
                }

                val list = mutableListOf<Product>()
                for (doc in value!!) {
                    val product = doc.toObject(Product::class.java)
                    product.docId = doc.id // 🔥 Đảm bảo luôn có Document ID chính xác
                    list.add(product)
                }
                onChange(list)
            }
    }
    // ================= GET PRODUCTS =================
    fun listenToProducts(
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("products")
            .addSnapshotListener { snapshots, error ->

                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                snapshots?.let {
                    _products.clear()

                    _products.addAll(it.mapNotNull { doc ->

                        val id = doc.getLong("id") ?: return@mapNotNull null

                        Product(
                            id = doc.getLong("id") ?: 0L,

                            name = doc.getString("name") ?: "",
                            brand = doc.getString("brand") ?: "",
                            description = doc.getString("description") ?: "",

                            price = doc.getDouble("price") ?: 0.0,
                            quantity = doc.getLong("quantity")?.toInt() ?: 0,
                            loai = doc.getLong("loai") ?: 0L,
                            category = doc.getString("category") ?: "",
                            sizes = doc.get("sizes") as? List<String> ?: emptyList(),
                            colors = doc.get("colors") as? List<String> ?: emptyList(),
                            // ✅ FIX CHUẨN
                            images = doc.get("images") as? List<String> ?: emptyList(),

                            rating = doc.getDouble("rating") ?: 0.0,

                            reviews = (doc.get("reviews") as? List<Map<String, Any>>)?.map {
                                Review(
                                    id = it["id"] as? String ?: "",
                                    productId = (it["productId"] as? Long) ?: 0L,
                                    userId = it["userId"] as? String ?: "",
                                    userName = it["userName"] as? String ?: "",
                                    userAvatar = it["userAvatar"] as? String ?: "",

                                    rating = (it["rating"] as? Double)?.toFloat() ?: 0f,
                                    comment = it["comment"] as? String ?: "",

                                    // ✅ FIX ĐÚNG
                                    createdAt = (it["createdAt"] as? Long)
                                        ?: (it["timestamp"] as? Long) // fallback nếu data cũ
                                        ?: 0L,
                                )
                            } ?: emptyList(),

                            createdAt = doc.getTimestamp("createdAt")
                        )
                    })

                    onSuccess()
                }
            }
    }
    suspend fun decreaseProductQuantity(
        productId: Long,
        quantityToDecrease: Int
    ): Boolean {

        return try {

            val snapshot = db.collection("products")
                .whereEqualTo("id", productId)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return false
            }

            val document = snapshot.documents.first()

            val currentQuantity =
                document.getLong("quantity")?.toInt() ?: 0

            // Không đủ hàng
            if (currentQuantity < quantityToDecrease) {
                return false
            }

            val newQuantity =
                currentQuantity - quantityToDecrease

            document.reference
                .update("quantity", newQuantity)
                .await()

            true

        } catch (e: Exception) {

            false
        }
    }
    // ================= ADD PRODUCT =================
    suspend fun addProduct(
        id: Long, // ✅ thêm ID LONG
        name: String,
        price: Double,
        description: String,
        brand: String,
        sizes: List<String>,
        quantity: Int,
        imageUrl: String
    ): Boolean {
        return try {

            val productData = hashMapOf(
                "id" to id, // ✅ QUAN TRỌNG
                "name" to name,
                "price" to price,
                "description" to description,
                "brand" to brand,
                "sizes" to sizes,
                "image" to imageUrl,
                "quantity" to quantity,
                "rating" to 0.0,
                "reviews" to emptyList<Map<String, Any>>()
            )

            db.collection("products")
                .document(id.toString()) // dùng string cho document
                .set(productData)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    // ================= DELETE =================
    suspend fun deleteProduct(productId: Long): Boolean {
        return try {
            db.collection("products")
                .document(productId.toString())
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // ================= UPDATE =================
    suspend fun updateProduct(
        productId: Long,
        name: String,
        price: Double,
        description: String,
        brand: String,
        sizes: List<String>,
        quantity: Int,
        imageUrl: String
    ): Boolean {
        return try {

            val productData = hashMapOf(
                "id" to productId,
                "name" to name,
                "price" to price,
                "description" to description,
                "brand" to brand,
                "sizes" to sizes,
                "image" to imageUrl,
                "quantity" to quantity
            )

            db.collection("products")
                .document(productId.toString())
                .update(productData as Map<String, Any>)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    // ================= ADD REVIEW =================
    suspend fun addReview(
        productId: Long,
        userId: String,
        rating: Float,
        comment: String
    ): Boolean {
        return try {

            val review = hashMapOf(
                "userId" to userId,
                "rating" to rating,
                "comment" to comment,
                "timestamp" to System.currentTimeMillis()
            )

            val docRef = db.collection("products").document(productId.toString())

            docRef.update("reviews", FieldValue.arrayUnion(review)).await()

            // cập nhật rating
            val snapshot = docRef.get().await()
            val reviews = snapshot.get("reviews") as? List<Map<String, Any>> ?: emptyList()

            val avg = reviews.map {
                (it["rating"] as? Double)?.toFloat() ?: 0f
            }.average()

            docRef.update("rating", avg).await()

            true
        } catch (e: Exception) {
            false
        }
    }

    // ================= GET BY ID =================
    suspend fun getProductById(
        productId: Long,
        onSuccess: (Product) -> Unit
    ) {
        try {
            val doc = db.collection("products")
                .document(productId.toString())
                .get()
                .await()

            if (doc.exists()) {

                val product = Product(
                    id = doc.getLong("id") ?: 0L,

                    name = doc.getString("name") ?: "",
                    brand = doc.getString("brand") ?: "",
                    description = doc.getString("description") ?: "",
                    category = doc.getString("category") ?: "",
                    price = doc.getDouble("price") ?: 0.0,
                    quantity = doc.getLong("quantity")?.toInt() ?: 0,
                    loai = doc.getLong("loai") ?: 0L,

                    sizes = doc.get("sizes") as? List<String> ?: emptyList(),
                    colors = doc.get("colors") as? List<String> ?: emptyList(),
                    // ✅ FIX CHUẨN
                    images = doc.get("images") as? List<String> ?: emptyList(),

                    rating = doc.getDouble("rating") ?: 0.0,

                    reviews = (doc.get("reviews") as? List<Map<String, Any>>)?.map {
                        Review(
                            id = it["id"] as? String ?: "",
                            productId = (it["productId"] as? Long) ?: 0L,
                            userId = it["userId"] as? String ?: "",
                            userName = it["userName"] as? String ?: "",
                            userAvatar = it["userAvatar"] as? String ?: "",

                            rating = (it["rating"] as? Double)?.toFloat() ?: 0f,
                            comment = it["comment"] as? String ?: "",

                            // ✅ FIX ĐÚNG
                            createdAt = (it["createdAt"] as? Long)
                                ?: (it["timestamp"] as? Long) // fallback nếu data cũ
                                ?: 0L,
                        )
                    } ?: emptyList(),

                    createdAt = doc.getTimestamp("createdAt")
                )

                onSuccess(product)
            }

        } catch (_: Exception) {}
    }
}
