package com.example.ck_fashionshopadmin.controller

import android.util.Log
import com.example.ck_fashionshopadmin.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class UserController {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val usersCollection = db.collection("users")
    fun listenUsers(
        onChange: (List<User>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection("users")
            .addSnapshotListener { value, error ->

                if (error != null) {

                    onError(error.message ?: "Lỗi")
                    return@addSnapshotListener
                }

                val users = value?.documents?.mapNotNull {

                    val user = it.toObject(User::class.java)

                    user?.documentId = it.id

                    user

                } ?: emptyList()

                if (users.isEmpty()) {

                    onChange(emptyList())
                    return@addSnapshotListener
                }

                var loadedCount = 0

                users.forEach { user ->

                    db.collection("orders")
                        .whereEqualTo("userId", user.id)
                        .get()
                        .addOnSuccessListener { result ->

                            val validOrders =
                                result.documents.filter {

                                    it.getString("status") != "CANCELLED"
                                }

                            user.totalOrders = validOrders.size

                            user.totalSpent =
                                validOrders.sumOf { doc ->

                                    doc.getLong("totalAmount")
                                        ?.toDouble()
                                        ?: 0.0
                                }

                            loadedCount++

                            if (loadedCount == users.size) {

                                onChange(users.toList())
                            }
                        }

                        .addOnFailureListener {

                            loadedCount++

                            if (loadedCount == users.size) {

                                onChange(users.toList())
                            }
                        }
                }
            }
    }

    //////////////////////////////////////////////////
    // 🔥 GET CURRENT USER
    //////////////////////////////////////////////////
    suspend fun getCurrentUser(): User? {
        val currentUser = auth.currentUser ?: return null

        return try {
            val document = usersCollection.document(currentUser.uid).get().await()

            if (document.exists()) {
                User(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    email = document.getString("email") ?: "",
                    phone = document.getString("phone") ?: "",
                    address = document.getString("address") ?: "",
                    photoUrl = document.getString("photoUrl") ?: "",
                    role = document.getString("role") ?: "user"
                )
            } else null

        } catch (e: Exception) {
            Log.e("UserController", "Get user error", e)
            null
        }
    }

    //////////////////////////////////////////////////
    // 🔥 UPDATE USER + UPLOAD ẢNH
    //////////////////////////////////////////////////

    suspend fun updateUser(
        userId: String,
        name: String,
        email: String,
        phone: String,
        address: String,
        imageBase64: String,
        role: String
    ): Boolean {

        return try {

            val userData = hashMapOf(

                "name" to name,

                "email" to email,

                "phone" to phone,

                "address" to address,

                "photoUrl" to imageBase64,

                "role" to role
            )

            usersCollection
                .document(userId)
                .update(userData as Map<String, Any>)
                .await()

            true

        } catch (e: Exception) {

            e.printStackTrace()

            false
        }
    }

    //////////////////////////////////////////////////
    // 🔥 LOGOUT
    //////////////////////////////////////////////////
    fun logout(): Boolean {
        return try {
            auth.signOut()
            true
        } catch (e: Exception) {
            Log.e("UserController", "Logout error", e)
            false
        }
    }

    //////////////////////////////////////////////////
    // 🔥 GET USER BY ID
    //////////////////////////////////////////////////
    fun getUserById(userId: String, onComplete: (User?) -> Unit) {
        usersCollection.document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = User(
                        id = document.id,
                        name = document.getString("name") ?: "Anonymous",
                        email = document.getString("email") ?: "",
                        phone = document.getString("phone") ?: "",
                        address = document.getString("address") ?: "",
                        photoUrl = document.getString("photoUrl") ?: "",
                        role = document.getString("role") ?: "user"
                    )
                    onComplete(user)
                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener {
                onComplete(null)
            }
    }
}