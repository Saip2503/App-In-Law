package com.example.legalaidchatbot

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/**
 * A singleton object to manage and provide easy access to the current user's data.
 * This abstracts the Firebase logic away from the UI components.
 */
object UserManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * @return The currently signed-in FirebaseUser, or null if no one is signed in.
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * @return The display name of the current user. Returns "Guest" if the user is null
     * or the name is not set. For email users, the name might be part of the email.
     */
    fun getUserDisplayName(): String {
        val user = auth.currentUser
        return user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.email?.split('@')?.firstOrNull()
            ?: "Guest"
    }

    /**
     * @return The email address of the current user, or a placeholder if not available.
     */
    fun getUserEmail(): String {
        return auth.currentUser?.email ?: "Not signed in"
    }

    /**
     * Signs the current user out of the application.
     */
    fun signOut() {
        auth.signOut()
    }
}
