package com.example.emptyactivity

import android.content.Context
import com.example.emptyactivity.interfaces.AuthRepository
import com.example.emptyactivity.repositories.AuthRepositoryFirebase
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class AppModule(
    private var appContext: Context
) {
    val authRepository: AuthRepository by lazy {
        AuthRepositoryFirebase(Firebase.auth)
    }
}
