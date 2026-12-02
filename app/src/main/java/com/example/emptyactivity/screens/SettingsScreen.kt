package com.example.emptyactivity.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.Routes
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.factories.SoundViewModelFactory
import com.example.emptyactivity.helpers.InputRowString
import com.example.emptyactivity.sealedClasses.ResultAuth
import com.example.emptyactivity.viewModels.AuthViewModel
import kotlin.math.roundToInt
import com.example.emptyactivity.viewModels.SoundViewModel
// Main Coder: Vlad & Tristan

/** Comment assisted by AI
 * SettingsScreen
 * --------------------------
 * A full-screen composable that centralizes audio settings, navigation links,
 * and basic account management (login, logout, username change, and gambling access).
 *
 * Core Concepts:
 *  - Uses `AuthViewModel` to observe the current user and a `signOutResult`
 *    `ResultAuth` state to drive sign‑out feedback and navigation.
 *  - Uses `SoundViewModel` to control sound and music volumes, exposing them
 *    through sliders that display live percentage values.
 *  - Adapts the width of the settings card based on screen orientation so the
 *    content remains comfortable in both portrait and landscape.
 *
 * Main Behaviors:
 *  - `LaunchedEffect(signOutResult)`:
 *      • Shows progress, success, or failure Snackbars for sign‑out.
 *      • On successful sign‑out → navigates back to `Routes.Main`.
 *  - Allows navigation to:
 *      • About Us screen.
 *      • Gamble screen (only when a logged‑in user exists).
 *  - For authenticated users:
 *      • Provides a username change field that calls `authViewModel.setUsername`.
 *      • Shows a Login/Sign Out button whose label and behavior depend on
 *        whether a user is currently logged in.
 *
 * UI Responsibilities:
 *  - Render a vertical gradient background with a top app bar row (back button
 *    and "SETTINGS" title).
 *  - Present a card containing volume sliders, links, and user controls inside
 *    a `LazyColumn` to keep content scrollable on smaller screens.
 *  - Show a bottom‑anchored `SnackbarHost` to surface sign‑out status and other
 *    brief feedback messages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory()),
    soundViewModel: SoundViewModel = viewModel(factory = SoundViewModelFactory(LocalContext.current)),
    enableLogin: Boolean = true){
    // Current navcontroller, for navigation
    val nav = LocalNavController.current

    // The state of the current user
    val userState = authViewModel.currentUser().collectAsState()

    // Savable field for the new username
    var username by rememberSaveable { mutableStateOf("") }

    // The state for the sign out result
    val signOutResult by authViewModel.signOutResult.collectAsState(ResultAuth.Inactive)
    // The state for the snackbar (little pop-up at the bottom of the screen)
    val snackbarHostState = remember { SnackbarHostState() }

    // When a sign out result is received
    LaunchedEffect(signOutResult) {
        signOutResult?.let {
            // If there's nothing happening, return
            if (it is ResultAuth.Inactive) {
                return@LaunchedEffect
            }

            // If the logout is in progress, show a snackbar message and return
            if (it is ResultAuth.InProgress) {
                snackbarHostState.showSnackbar("Sign-out In Progress")

                return@LaunchedEffect
            }

            // If the logout is successful, show a snackbar message and navigate to main screen
            // Else, show a failure message
            if (it is ResultAuth.Success && it.data) {
                snackbarHostState.showSnackbar("Sign-out Successful")

                nav.navigate(Routes.Main)
            } else if (it is ResultAuth.Failure || it is ResultAuth.Success) {
                //Not sure if it can ge to this point
                snackbarHostState.showSnackbar("Sign-Out Unsuccessful")
            }
        }
    }

    // The brush for the background
    val bgGradiant = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF3B82F6)))

    // The current configuration, for screen orientation
    val configuration = LocalConfiguration.current

    // Width of the content display
    var width = 1f

    // Halves the width if it's in landscape, preventing the content from being too large.
    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            width = 0.5f
        }
    }

    // Box with a background
    Box(modifier = Modifier.fillMaxSize().background(bgGradiant)) {
        Column(
            modifier = Modifier.padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title of the page with the 'go back' button
            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(
                        Icons.Default.ArrowBack, "Back", tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "SETTINGS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.size(48.dp))
            }

            // The card with all the content in it. Also contains a lazycolumn to make sure that all content is available in both landscape and portrait
            Card(
                Modifier.padding(vertical = 20.dp).fillMaxWidth(width),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.9f))
            ) {
                LazyColumn(Modifier.padding(10.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    item {
                        Text(
                            "Volume",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    // Sound volume slider, with label and percentage
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Sound",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            Slider(
                                value = soundViewModel.SoundsVolume,
                                onValueChange = {
                                    soundViewModel.setSoundVolume(it)
                                },
                                steps = 9,
                                modifier = Modifier.weight(0.5f).padding(horizontal = 5.dp)
                            )
                            Text(
                                "${(soundViewModel.SoundsVolume * 100).roundToInt()}%",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    // Music volume slider, with label and percentage
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Music",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            Slider(
                                value = soundViewModel.MusicVolume,
                                onValueChange = {
                                    soundViewModel.setMusicVolume(it)
                                },
                                steps = 9,
                                modifier = Modifier.weight(0.5f).padding(horizontal = 5.dp)
                            )
                            Text(
                                "${(soundViewModel.MusicVolume * 100).roundToInt()}%",
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    item {
                        Text(
                            "Links",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    // About Us navigation button
                    item {
                        Button(
                            modifier = Modifier.padding(2.dp),
                            onClick = {
                            // About Us Screen
                            nav.navigate(Routes.AboutUs)
                        } /* You can also set your color or paddings etc */) {
                            Text(
                                "About Us",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    // If the user is not logged in, do not allow them to gamble
                    if (userState.value != null && userState.value!!.email != "") {
                        item {
                            Button(
                                modifier = Modifier.padding(5.dp),
                                onClick = {
                                    nav.navigate(Routes.Gamble)
                                } /* You can also set your color or paddings etc */) {
                                Text(
                                    "Gamble",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            "User",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (userState.value != null && userState.value!!.email != "") {
                        item {
                            InputRowString(
                                "Username",
                                "i.e. username123",
                                username,
                                {
                                    username = it
                                }
                            )

                            Button(
                                modifier = Modifier.padding(5.dp),
                                onClick = {
                                    authViewModel.setUsername(username)

                                    username = ""
                                }
                            ) {
                                Column {
                                    Text("Change Username")
                                }
                            }
                        }
                    }

                    // If login is enabled (not game pause menu mode)
                    if (enableLogin) {
                        item {
                            // Login / Logout button
                            Button(
                                modifier = Modifier.padding(5.dp),
                                onClick = {
                                    if (userState.value == null || userState.value!!.email == "") {
                                        nav.navigate(Routes.Login)
                                    } else {
                                        authViewModel.signOut()

                                        // Sends to main if it was successful with the signOutResult LaunchedEffect
                                    }
                                }) {
                                Text(
                                    if (userState.value == null || userState.value!!.email == "") "Login" else "Sign Out",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Box to have the snackbar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .align(Alignment.BottomCenter)
        ) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                snackbar = { data ->
                    Snackbar(
                        dismissAction = {
                            IconButton(onClick = { data.dismiss() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss"
                                )
                            }

                        },
                        actionOnNewLine = false
                    ) {
                        Text(data.visuals.message)
                    }
                }
            )
        }
    }
}