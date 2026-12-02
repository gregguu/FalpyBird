package com.example.emptyactivity.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ComponentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.R
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.helpers.Sprites
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.viewModels.AuthViewModel
import com.example.emptyactivity.data.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlin.apply
import kotlin.jvm.java

data class LeaderboardEntry(val rank: Int, val playerName: String, val score: Int)
// Main Coder: Greg did the design, Tristan did the logic

/** Comment assisted by AI
 * LeaderboardScreen
 * --------------------------------
 * A full-screen composable that shows the global top scores, pulls user data
 * from Firebase Realtime Database, and renders a styled leaderboard list.
 *
 * Core Concepts:
 *  - Uses a `SnapshotStateList<LeaderboardEntry>` seeded with default entries,
 *    then updates it with user data fetched from the "users" node in Firebase.
 *  - Maintains a local in-memory top‑10 leaderboard by walking the list and
 *    inserting higher scores while shifting existing entries down.
 *  - Highlights the top player in a dedicated "champion" card and renders the
 *    remaining entries in a scrollable `LazyColumn`.
 *
 * Main Behaviors:
 *  - Uses a single‑value Firebase listener to load all users, map them to our custom User class,
 *    and update the leaderboard list in place so Compose recomposes correctly.
 *  - Provides two navigation modes:
 *      • In‑app mode → back navigation via `NavController`.
 *      • External "launcher" mode → returns a selected placement’s score as an
 *        `Activity` result when `placement` is non‑null.
 *  - Shows a special action button when `placement` is provided, allowing another
 *    app/activity to query a specific rank’s high score.
 *
 * UI Responsibilities:
 *  - Draw a game background using the shared sprite sheet.
 *  - Render a large header, trophy card for rank 1, and a styled list of ranks.
 *  - Delegate individual row rendering to `LeaderboardItem`, which colors the
 *    top 3 ranks (gold, silver, bronze) and centers the "rank | name | score" text.
 */
@SuppressLint("RestrictedApi")
@Composable
fun LeaderboardScreen(placement: String? = null, authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())){
    val nav = LocalNavController.current
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird)

    val localContext = LocalContext.current

    val activity = localContext as ComponentActivity

    // Initialize a list of data to display
    // If enough users get high enough scores, these will not be on the leaderboard
    val leaderboardData = remember {
        mutableStateListOf(
            LeaderboardEntry(1, "Ian", 10),
            LeaderboardEntry(2, "Vik", 9),
            LeaderboardEntry(3, "Talib", 8),
            LeaderboardEntry(4, "Taylor", 7),
            LeaderboardEntry(5, "SemiPro", 6),
            LeaderboardEntry(6, "SoCool", 5),
            LeaderboardEntry(7, "Aref", 4),
            LeaderboardEntry(8, "Mia", 3),
            LeaderboardEntry(9, "Jhin", 2),
            LeaderboardEntry(10, "NoobGamer", 1),
        )
    }

    // Get a reference to where the users are in the database
    val usersRef = FirebaseDatabase
        .getInstance()
        .getReference("users")

    // Get the data for all users from the database
    usersRef.addListenerForSingleValueEvent(object: ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            // For each user in our database
            snapshot.children.forEach { databaseUser ->
                // Get the user data into our custom User object
                val user = databaseUser.getValue(User::class.java)

                // Variable used to shift the placements if needed
                var previous: LeaderboardEntry? = null

                // Go through the leaderboard entries, could not be a foreach because
                // it does not allow you to edit the entry you are at (leaderboardUser)
                // Had help from AI to remember that you need to replace the entire object
                // in the snapshotStateList to actually trigger recomposition, not just
                // replacing values inside it.
                for (i in 0..9) {
                    // Could not have a variable for leaderboardData[i] because
                    // variable = leaderboardData[i] makes a COPY of the object, not a
                    // reference to it. Had help from AI to figure this out.

                    if (previous != null) {
                        // Helper variable to store user data before swapping entries
                        val helper = leaderboardData[i].copy()

                        // Swap the current position with the previous position on the leaderboard
                        leaderboardData[i] = LeaderboardEntry(helper.rank, previous.playerName, previous.score)

                        previous = LeaderboardEntry(previous.rank, helper.playerName, helper.score)

                        // Continue through the loop
                        continue
                    }

                    // If the database user's score is higher than the leaderboard user's score
                    if (user!!.highScore > leaderboardData[i].score) {
                        // Set the leaderboard user as the previous user
                        previous = leaderboardData[i].copy()

                        // Set the user data into the current leaderboard user
                        leaderboardData[i] = LeaderboardEntry(leaderboardData[i].rank, user.username, user.highScore)
                    }
                }
            }
        }

        override fun onCancelled(error: DatabaseError) {
            println("DATABASE ERROR OCCURRED: ${error.message}")
        }

    })



    // Box to show the background
    Box(modifier = Modifier.fillMaxSize()){
        Canvas(Modifier.fillMaxSize()){
            renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = Sprites.BG_NIGHT)
        }


        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Button to go back
            IconButton(onClick = {
                // Placement is the sent placement from the leaderboard launcher
                if (placement != null) {
                    val resultIntent = activity.intent

                    // Add the result to a result intent
                    resultIntent.putExtra("leaderboardResult", "---")

                    // Add the result to the context to send it back to the leaderboard launcher
                    localContext.setResult(Activity.RESULT_OK, resultIntent)

                    localContext.finish()
                }
                else {
                    nav.popBackStack()
                }
            }) {
                Icon(imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp))
            }

            Text(text = "Leaderboard", fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))

            if (placement != null) {
                // Button to get the score of the placement that was sent from the leaderboard launcher
                Button(
                    onClick = {
                        // Create a result intent to send back to the launcher app and add
                        // the highscore of the passed placement to it
                        val resultIntent = Intent().apply {
                            putExtra("leaderboardResult", leaderboardData[placement.toInt() - 1].score.toString())
                        }

                        // Add the result intent to the activity
                        activity.setResult(Activity.RESULT_OK, resultIntent)

                        activity.finish()
                    }
                ) {
                    Text("Get Placement #${placement} highscore")
                }
            }

            // Card that holds the top placed person
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD700)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🏆${leaderboardData.firstOrNull()?.rank ?: "-"}: ${leaderboardData.firstOrNull()?.playerName ?: "---"} | ${leaderboardData.firstOrNull()?.score ?: "---"}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                // Column that holds all the leaderboard placements
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 8.dp)
                ) {
                    items(leaderboardData) { entry ->
                        LeaderboardItem(entry = entry)
                    }
                }
            }
        }
    }
}

/**
 * Renders a single leaderboard entry.
 *
 * - Rank 1 → Gold background
 * - Rank 2 → Silver background
 * - Rank 3 → Bronze background
 * - Others → Light grey
 *
 * The card is centered and shows:
 *   "<rank> | <player name> | <score>"
 */
@Composable
fun LeaderboardItem(entry: LeaderboardEntry){
    // Podium highlight colors
    val backgroundColor = when (entry.rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> Color(0xFFF5F5F5) // Standard
    }
  Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = backgroundColor), elevation = CardDefaults.cardElevation(defaultElevation = if (entry.rank <= 3) 4.dp else 2.dp)){
            Text(text = "${entry.rank} | ${entry.playerName} | ${entry.score}", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = TextAlign.Center)
    }
}