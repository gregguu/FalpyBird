package com.example.emptyactivity.repositories

import com.example.emptyactivity.data.User
import com.example.emptyactivity.interfaces.AuthRepository
import com.example.emptyactivity.sealedClasses.BirdColor
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import kotlin.reflect.typeOf
// Main Coder: Tristan
// But everyone added methods to update different fields in the database

/** Comment assisted by AI
 * Repository implementation that wraps FirebaseAuth and Realtime Database to provide
 * a single source of truth for authenticated user state and profile data.
 *
 * Exposes the currently signed-in user as a `StateFlow<User?>`, kept in sync with
 * Firebase via `FirebaseAuth.AuthStateListener`.
 *
 * Responsibilities:
 *  - Handle sign up, sign in, and sign out with Firebase Authentication
 *  - Create, load, and update the user's data in Realtime Database
 *  - Keep in-memory `User` state synchronized with remote changes
 *  - Provide helper methods for updating gameplay-related fields
 *    (coins, scores, skins, and settings)
 */
class AuthRepositoryFirebase(private val auth: FirebaseAuth): AuthRepository {
    // The state flow for our current user as our custom class
    private val currentUserStateFlow = MutableStateFlow(auth.currentUser?.toUser())

    // Initialize the class with the current user flow as the firebase authentication user
    init {
        auth.addAuthStateListener { firebaseAuth ->
            currentUserStateFlow.value = firebaseAuth.currentUser?.toUser()
        }
    }

    // Get the current user flow
    // Must collect from the flow to get the user
    override fun currentUser(): StateFlow<User?> {
        return currentUserStateFlow
    }

    // Sign up with the firebase authentication service
    // Username can be empty
    override suspend fun signUp(
        email: String,
        password: String,
        confirmPassword: String,
        username: String
    ): Boolean {
        // If their passwords don't match, give them a warning
        if (password != confirmPassword) {
            return false
        }

        try {
            // Use the firebase authentication service to create a new user
            auth.createUserWithEmailAndPassword(email, password).await()

            // Method to create a new user or load their data from the database
            this.loadOrCreateDatabaseUser(username)

            // Tell the user it was successful
            return true
        } catch (e: Exception) {
            // There was an error, tell the user something went wrong
            return false
        }
    }

    // Sign in with the firebase authentication service
    override suspend fun signIn(email: String, password: String): Boolean {
        try {
            // Use the firebase authentication service to check if that
            // email and password combination is linked to an account
            auth.signInWithEmailAndPassword(email, password).await()

            // Method to load the user's data from the database
            this.loadOrCreateDatabaseUser()

            // Tell the user it was successful
            return true
        }
        catch (e: Exception) {
            // There was an error, tell the user something went wrong
            return false
        }
    }

    // Sign out with the firebase authentication service
    override fun signOut() {
        // Reset the current user flow
        currentUserStateFlow.value = User()

        // Use the firebase authentication service to sign the current user out
        auth.signOut()
    }

    // Delete the user from our database and the authenticator
    // Database interaction made with help from AI
    override suspend fun delete() {
        // Get the user's id
        val userId = auth.currentUser?.uid

        if (userId != null) {
            // delete the user from the realtime database
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .removeValue()
                .await()
        }

        // Delete from the authenticator
        auth.currentUser?.delete()?.await()

        // Reset the current user flow
        currentUserStateFlow.value = User()
    }

    // Set the current user's username in our realtime database
    // Database interaction made with help from AI
    override fun setUsername(username: String) {
        if (auth.currentUser != null) {
            // Get the current user's id
            val userId = auth.currentUser!!.uid

            // Update the database with the new username
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("username")
                .setValue(username)

            // Set the username for the current user flow
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(username = username)
        }
    }

    // Function to set a user as anonymous, which means that they will get an "Anonymous" default
    // value for their username. This function is used when someone wants to play the game
    // without logging in.
    override fun setUserAnonymous() {
        currentUserStateFlow.value = User()
    }

    // Update the current user's highscore in our realtime database
    override fun updateHighScore(highScore: Int) {
        if (auth.currentUser != null) {
            // Get the current user's id
            val userId = auth.currentUser!!.uid

            // Update the database with the new highscore
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("highScore")
                .setValue(highScore)

            // Set the high score for the current user flow
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(highScore = highScore)
        }
    }

    override fun updateCoins(amount: Int){
        if (auth.currentUser != null){
            // Get current Users ID
            val userId = auth.currentUser?.uid ?: return

            // Update the database with the new coin amount
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("coins")
                .setValue(amount)

            // Update current user floew with the new coin value
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(coins = amount)
        }
    }

    override fun updateSoundVolume(volume: Float){
        if (auth.currentUser != null){
            // Get current Users ID
            val userId = auth.currentUser?.uid ?: return

            // Update the database with the new sound volume
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("soundVolume")
                .setValue(volume)

            // Update current user flow with the new sound volume
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(soundVolume = volume)
        }
    }

    override fun updateMusicVolume(volume: Float){
        if (auth.currentUser != null){
            // Get current Users ID
            val userId = auth.currentUser?.uid ?: return

            // Update the database with the new music volume
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("musicVolume")
                .setValue(volume)

            // Update current user flow with the new music volume
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(musicVolume = volume)
        }
    }

    // Update the current user's unlocked skins with a new skin in our realtime database
    override fun updateUnlockedSkins(newSkin: BirdColor) {
        if (auth.currentUser != null) {
            // Get current User's Id
            val userId = auth.currentUser!!.uid

            // Get the key of a new pushed item for the skins
            // I got the key for this push so that I could set the same key
            // for the current user flow new skin push, just for consistency
            // Update the database with a new unlocked skin
            val newItemKey = FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("unlockedSkins")
                .push()
                .key

            // Edit the new pushed skin with the skin info
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("unlockedSkins")
                .child(newItemKey!!)
                // Save the name of the class to the database
                .setValue(newSkin.javaClass.name)

            // Get the current unlocked skins
            var unlockedSkins: MutableMap<String, String> = currentUserStateFlow.value!!.unlockedSkins as MutableMap<String, String>

            // Add the new skin
            unlockedSkins.put(newItemKey, newSkin.javaClass.name)

            // Update current user flow with the new unlocked skins
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(
                unlockedSkins = unlockedSkins
            )
        }
    }

    // Update the current user's currently equipped skin in our realtime database
    override fun updateCurrentSkin(newCurrentSkin: BirdColor) {
        if (auth.currentUser != null) {
            // Get current User's Id
            val userId = auth.currentUser!!.uid

            // Update the database with the new current skin
            FirebaseDatabase
                .getInstance()
                .getReference("users")
                .child(userId)
                .child("currentSkin")
                .setValue(newCurrentSkin.javaClass.name)

            // Update current user flow with the new current skin
            currentUserStateFlow.value = currentUserStateFlow.value?.copy(currentSkin = newCurrentSkin.javaClass.name)
        }
    }

    // Method to load user data into our app or create a new user from our realtime database
    // Database interaction made with help from AI
    private fun loadOrCreateDatabaseUser(username: String = "") {
        // Get the user's ID from the realtime database
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        // Get a reference to the user using the ID
        val userRef = FirebaseDatabase
            .getInstance()
            .getReference("users")
            .child(userId!!)

        // If the user has data in the database, load it, else, create a new entry in the database
        userRef.addListenerForSingleValueEvent(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // If user has data
                if (snapshot.exists()) {
                    // Get the user's data into our custom User class
                    val userData = snapshot.getValue(User::class.java)

                    // Make the current user flow have the users data
                    currentUserStateFlow.value = userData

                // If the user does not exist
                } else {
                    // Create the new user
                    val newUser = User(email = auth.currentUser?.email ?: "")

                    // Add the new user to the database
                    userRef.setValue(newUser).addOnCompleteListener { task ->
                        // If it worked
                        if (task.isSuccessful) {
                            // Set the current user flow to the new user
                            currentUserStateFlow.value = newUser

                            // Set their username if they added one
                            if (username.isNotEmpty()) {
                                setUsername(username)
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                print(error.message)
            }
        })
    }
}

// Method to turn a firebase user object into our custom user object
private fun FirebaseUser?.toUser(): User? {
    return this?.let {
        if (it.email == null)
            null
        else
            User(
                email = it.email!!
            )
    }
}