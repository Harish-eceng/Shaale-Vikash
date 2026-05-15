package com.shaalevikas.repositories

import com.google.firebase.auth.FirebaseUser
import com.shaalevikas.firebase.FirebaseProvider
import com.shaalevikas.models.AppUser
import com.shaalevikas.utils.Constants
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseProvider.auth
    private val db = FirebaseProvider.firestore

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun login(email: String, password: String): FirebaseUser {
        return auth.signInWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Unable to sign in. Please try again.")
    }

    suspend fun signup(name: String, email: String, password: String, role: String): AppUser {
        val firebaseUser = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Unable to create account.")
        val appUser = AppUser(uid = firebaseUser.uid, name = name.trim(), email = email.trim(), role = role)
        db.collection(Constants.USERS).document(firebaseUser.uid).set(appUser).await()
        return appUser
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    suspend fun getUser(uid: String = auth.currentUser?.uid.orEmpty()): AppUser? {
        if (uid.isBlank()) return null
        return db.collection(Constants.USERS).document(uid).get().await().toObject(AppUser::class.java)
    }

    fun logout() {
        auth.signOut()
    }
}
