package com.ironmeddie.stogramm.data.data.remote


import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class FirebaseAuthApp() {

    val auth: FirebaseAuth?
        get() {
            try {
                return Firebase.auth
            } catch (e: IllegalStateException) {
                Log.d("FirebaseAuthApp", e.localizedMessage ?: "")
            }
            return null
        }

    fun checkAuth(): Boolean {
        return auth?.currentUser != null
    }

    suspend fun signIn(email: String, password: String) =
        auth?.signInWithEmailAndPassword(email, password)?.await()?.user?.uid

    suspend fun registerNew(email: String, password: String) =
        auth?.createUserWithEmailAndPassword(email, password)?.await()?.user?.uid

    fun signOut() {
        Firebase.auth.signOut()
    }
}


