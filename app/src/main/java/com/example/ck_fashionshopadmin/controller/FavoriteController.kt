package com.example.ck_fashionshopadmin.controller


import com.example.ck_fashionshopadmin.model.Favorite
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FavoriteController {

    private val db = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val favoriteCollection =
        db.collection("favorites")

    //////////////////////////////////////////////////
    // ADD FAVORITE
    //////////////////////////////////////////////////

    fun addFavorite(
        favorite: Favorite,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {

        favoriteCollection
            .add(favorite)

            .addOnSuccessListener {

                onSuccess()
            }

            .addOnFailureListener {

                onError(it.message ?: "Error")
            }
    }

    //////////////////////////////////////////////////
    // REMOVE FAVORITE
    //////////////////////////////////////////////////

    fun removeFavorite(
        productId: Long
    ) {

        val userId =
            auth.currentUser?.uid ?: return

        favoriteCollection
            .whereEqualTo("userId", userId)
            .whereEqualTo("productId", productId)

            .get()

            .addOnSuccessListener {

                for (doc in it.documents) {

                    favoriteCollection
                        .document(doc.id)
                        .delete()
                }
            }
    }

    //////////////////////////////////////////////////
    // GET FAVORITES
    //////////////////////////////////////////////////

    fun getFavorites(
        onResult: (List<Favorite>) -> Unit
    ) {

        val userId =
            auth.currentUser?.uid ?: return

        favoriteCollection

            .whereEqualTo("userId", userId)

            .addSnapshotListener { snapshot, _ ->

                val list =
                    snapshot?.documents?.mapNotNull {

                        it.toObject(Favorite::class.java)

                    } ?: emptyList()

                onResult(list)
            }
    }

    //////////////////////////////////////////////////
    // CHECK FAVORITE
    //////////////////////////////////////////////////

    fun isFavorite(
        productId: Long,
        onResult: (Boolean) -> Unit
    ) {

        val userId =
            auth.currentUser?.uid ?: return

        favoriteCollection

            .whereEqualTo("userId", userId)

            .whereEqualTo("productId", productId)

            .get()

            .addOnSuccessListener {

                onResult(!it.isEmpty)
            }
    }
}