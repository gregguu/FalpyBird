package com.example.emptyactivity.screens
// Main Code: Vlad
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.helpers.InputRowString

/**
 * Contact Us screen
 *
 * Displays a field for the email of the sender, a field for the phone number of the sender and a field for the message itself.
 * Also a 'send' button that does nothing. We didn't implement the feedback collection.
 */
@ExperimentalMaterial3Api
@Composable
fun ContactScreen() {
    // Current navcontroller, for navigation
    val nav = LocalNavController.current

    // The current configuration, for screen orientation
    val configuration = LocalConfiguration.current

    // Saveable fields for the textfields
    var email by rememberSaveable {mutableStateOf("")}
    var phoneNumber by rememberSaveable {mutableStateOf("")}
    var message by rememberSaveable {mutableStateOf("")}

    // The brush for the background
    val bgGradiant = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF3B82F6)))

    // Width of the content display
    var width = 1f

    // Halves the width if it's in landscape, preventing the content from being too large.
    when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> {
            width = 0.5f
        }
    }

    // Box with a background
    Box(modifier = Modifier.fillMaxSize().background(bgGradiant)){
        Column(modifier = Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            // Title of the page with the 'go back' button
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White,
                    modifier = Modifier.size(28.dp)) }

                Text(text = "CONTACT US", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 2.sp)
                Spacer(Modifier.size(48.dp))
            }

            // The card with all the content in it. Also contains a lazycolumn to make sure that all content is available in both landscape and portrait
            Card(
                Modifier.weight(0.5f).padding(vertical = 20.dp).fillMaxWidth(width),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.9f))) {
                LazyColumn(Modifier.padding(10.dp).fillMaxWidth()) {
                    item {
                        // Email input field
                        InputRowString(
                            "Email",
                            "i.e. joe@bob.com",
                            email,
                            {
                                email = it
                            })
                    }
                    item {
                        // Phone number input field
                        InputRowString(
                            "Phone Number",
                            "000-000-0000",
                            phoneNumber,
                            {
                                phoneNumber = it
                            })
                    }
                    item {
                        // Message input field
                        InputRowString(
                            "Message",
                            "Type your message here...",
                            message,
                            {
                                message = it
                            })
                    }
                }
            }

            // Button for sending the feedback / message. Doesn't do anything because we don't want to hear complaints.
            Button(onClick = {
            },
                colors = ButtonDefaults.buttonColors(Color(0xFF1E293B).copy(0.9f))) {
                Text(text = "Send")
            }
        }
    }
}