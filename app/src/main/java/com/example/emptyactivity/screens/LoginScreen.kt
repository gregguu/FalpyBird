package com.example.emptyactivity.screens
// Main Code: Vlad & Tristan
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ComponentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.Routes
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.helpers.InputRowString
import com.example.emptyactivity.sealedClasses.ResultAuth
import com.example.emptyactivity.viewModels.AuthViewModel

/** Comment assisted by AI
 * LoginScreen
 * ------------------------
 * A full-screen composable that handles user authentication, supports optional
 * prefilled credentials, and exposes clear feedback via Snackbars.
 *
 * Core Concepts:
 *  - Uses `AuthViewModel` to drive a `signInResult` state (`ResultAuth`) that
 *    reflects inactive, in‑progress, success, or failure states.
 *  - Accepts optional `prefilledUsername` and `prefilledPassword` to allow
 *    external callers (e.g., another Activity/app) to auto-trigger a sign‑in
 *    attempt when both are non‑blank.
 *  - Adapts layout width based on orientation so the card stays compact in
 *    landscape and full-width in portrait.
 *
 * Main Behaviors:
 *  - `LaunchedEffect(prefilledUsername, prefilledPassword)` auto‑calls `signIn`
 *    when credentials are provided.
 *  - `LaunchedEffect(signInResult)`:
 *      • Shows progress, success, or failure Snackbars.
 *      • On success with prefilled credentials → returns a result string to the
 *        caller Activity instead of navigating.
 *      • On success without prefill → navigates into the Main screen.
 *      • On failure → reports a generic “incorrect password or account” message
 *        and optionally returns an error result to the caller.
 *  - "Continue without account" sets an anonymous user in `AuthViewModel` and
 *    navigates to the main screen without persisting any account data.
 *
 * UI Responsibilities:
 *  - Render a vertical gradient background and centered login card.
 *  - Display input fields for email and password using `InputRowString`.
 *  - Provide primary actions: Login, Register, and Continue without account.
 *  - Show a persistent note that anonymous users cannot gamble for or change
 *    bird skins, plus a bottom‑anchored SnackbarHost for auth feedback.
 */
@SuppressLint("RestrictedApi")
@ExperimentalMaterial3Api
@Composable
fun LoginScreen(authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory()), prefilledUsername: String? = null, prefilledPassword: String? = null) {
    val nav = LocalNavController.current
    val localContext = LocalContext.current
    val activity = localContext as? ComponentActivity

    var email by rememberSaveable {mutableStateOf(prefilledUsername ?: "")}
    var password by rememberSaveable {mutableStateOf(prefilledPassword ?: "")}
    
    val configuration = LocalConfiguration.current

    val signInResult by authViewModel.signInResult.collectAsState(ResultAuth.Inactive)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(prefilledUsername, prefilledPassword) {
        if(prefilledUsername?.isNotBlank() == true && prefilledPassword?.isNotBlank() == true){
            authViewModel.signIn(prefilledUsername, prefilledPassword)
        }
    }
    LaunchedEffect(signInResult) {
        signInResult?.let {
            if (it is ResultAuth.Inactive) {
                return@LaunchedEffect
            }

            if (it is ResultAuth.InProgress) {
                snackbarHostState.showSnackbar("Sign-in In Progress")

                return@LaunchedEffect
            }

            if (it is ResultAuth.Success && it.data) {
                snackbarHostState.showSnackbar(
                    "Sign-in Successful. Redirecting to Main screen.",
                    duration = SnackbarDuration.Short
                )

                if(prefilledUsername?.isNotBlank() == true && activity != null){
                    val resultIntent = Intent().apply {
                        putExtra("loginResult", "Login Successful for $prefilledUsername!")
                    }
                    activity.setResult(Activity.RESULT_OK, resultIntent)
                    // activity.finish()
                } else {
                    nav.navigate(Routes.Main)
                }
            } else if (it is ResultAuth.Failure || it is ResultAuth.Success) {
                val errorMessage = "Sign-in Unsuccessful. " +
                        "Incorrect password or account does not exist."
                snackbarHostState.showSnackbar(
                    // If the result what successful, but there is no data,
                    // there is no way to know what the error was,
                    // so for now it will be a string with all the potential errors
                    // that the user had while signing up
                    errorMessage
                )

                if (prefilledUsername?.isNotBlank() == true && activity != null) {
                    val resultIntent = Intent().apply {
                        putExtra("loginResult", "Login Failed: $errorMessage")
                    }

                    activity.setResult(Activity.RESULT_OK, resultIntent)
                    activity.finish()
                }
            }
        }
    }

    var width = 1f
    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            width = 0.5f
        }
    }

    val bgGradiant = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF3B82F6)))

    Box(modifier = Modifier.fillMaxSize().background(bgGradiant)){
        Column(modifier = Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White,
                    modifier = Modifier.size(28.dp)) }

                Text(text = "LOGIN", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 2.sp)
                Spacer(Modifier.size(48.dp))
            }

            Card(
                Modifier.weight(0.5f).padding(vertical = 20.dp).fillMaxWidth(width),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.9f))) {
                LazyColumn(Modifier.padding(10.dp).fillMaxWidth()) {
                    item {
                        InputRowString(
                            "Email",
                            "i.e. joe@bob.com",
                            email,
                            {
                                email = it
                            })
                    }
                    item {
                        InputRowString(
                            "Password",
                            "Password",
                            password,
                            {
                                password = it
                            },
                            isPassword = true)
                    }
                }
            }

            Row (horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    // Check login and send user to main screen
                    authViewModel.signIn(email, password)

                    // Gets sent to the main screen from the alunched effect of signInResult
                },
                    colors = ButtonDefaults.buttonColors(Color(0xFF1E293B).copy(0.9f))) {
                    Text("Login")
                }
                Button(onClick = {
                    // Send user to register screen
                    nav.navigate(Routes.Register)
                },
                    colors = ButtonDefaults.buttonColors(Color(0xFF1E293B).copy(0.9f))) {
                    Text("Register")
                }
            }
            Button(onClick = {
                    // If the user continues without an account, set the user flow to a new
                    // user, but do not save any data to the database
                    authViewModel.setUserAnonymous()

                    nav.navigate(Routes.Main)
                },
                colors = ButtonDefaults.buttonColors(Color(0xFF1E293B).copy(0.9f))
            ) {
                Column {
                    Text("Continue without account")
                }
            }


            Text(
                "Please note that, without an account, you can not gamble for new skins or change the current skin of your bird.",
                color = Color.White,
                textAlign = TextAlign.Center
            )

            if (width == 1f) {
                Spacer(
                    modifier = Modifier.fillMaxWidth().weight(1.15f)
                )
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