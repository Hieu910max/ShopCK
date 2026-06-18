package com.example.ck_fashionshopadmin.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseHelper {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
}