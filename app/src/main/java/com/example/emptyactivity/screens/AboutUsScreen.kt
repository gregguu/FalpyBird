package com.example.emptyactivity.screens
// Main Code: Greg
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.Routes

/**
 * Represents an individual team member for the "Meet the Team" section.
 *
 * @param name   Member's name
 * @param role   Their role / funny description
 * @param emoji  Emoji used as avatar
 */
data class TeamMember(val name: String, val role: String, val emoji: String)

/**
 * Represents an achievement card for the "Our Achievements" section.
 *
 * @param title       Name of the achievement
 * @param description Short line explaining it
 * @param icon        Emoji icon shown above it
 */
data class Achievement(val title: String, val description: String, val icon: String)

/**
 * About / credits screen for the game.
 *
 * Shows:
 * - Back button and title
 * - Studio name & short tagline
 * - Story card
 * - Team members
 * - Fun achievements
 * - Footer with contact + version info
 */
@Composable
fun AboutUsScreen() {
    val nav = LocalNavController.current
    // Background vertical gradient (dark → light blue)
    val bgGradiant = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF3B82F6), ))

    // Team list displayed as cards
    val teamMembers = listOf(TeamMember("Tristan", "Programmer/tristoon", "👩‍🎨"),
        TeamMember("Vlad", "Programmer/Russian", "🎮"), TeamMember("Greg",  "Programmer/????",  "👨‍💻"),)

    // Silly/fun achievements
    val achievements = listOf(Achievement("Game of the Year", "2025 Bird Is The Word Award", "🏆"),
        Achievement("5 Trillion+ Downloads", "Worldwide Players", "⭐"),
        Achievement("Best Mobile Game", "Trust me Bro", "💎"),
        Achievement("15000+ Countries", "Global Reach", "🌍"))

    Box(Modifier.fillMaxSize().background(bgGradiant)){
        // Scrollable column for all content
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            // Top bar: back button, title, spacer
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White,
                        modifier = Modifier.size(28.dp)) }

                    Text(text = "ABOUT US", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 2.sp)

                    // Spacer to visually balance the row with the back button
                    Spacer(Modifier.size(48.dp))
                }
            }

            // Studio logo / main heading
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 32.dp)) { 
                    Text("🎮", fontSize = 60.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("BirdIsTheWord Studios Inc.", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 2.sp)
                    Text("Creating and Flapping Since 2025", fontSize = 14.sp, color = Color.White.copy(0.8f), fontStyle = FontStyle.Italic, modifier = Modifier.padding(top = 8.dp))
                }
            }

            // Story card
            item {
                InfoCard(title = "OUR STORY", text = "We are a team of young passionate software developers, however not as much as we are passionate of video games! So... e set out to create our very own video game!")
            }

            // Team section
            item {
                SectionTitle("MEET THE TEAM")
                // Group team members into rows of 2
                teamMembers.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)){
                        row.forEach { member ->
                            Card(Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.9f))){
                                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally){
                                    // Circular avatar with emoji
                                    Box(Modifier.size(60.dp).clip(CircleShape).background(Color(0xFF475569)), contentAlignment = Alignment.Center){
                                        Text(member.emoji, fontSize = 28.sp)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(member.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                    Text(member.role, fontSize = 11.sp, color = Color(0xFF60A5FA), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Achievements section
            item {
                SectionTitle("OUR ACHIEVEMENTS")

                // Splits achievements into a row containing 2 achievements per row
                achievements.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)){
                        row.forEach { achievement ->
                            Card(Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.9f))){
                                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally){
                                    Text(achievement.icon, fontSize = 36.sp, modifier = Modifier.padding(bottom = 8.dp))
                                    Text(achievement.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), textAlign = TextAlign.Center, maxLines = 2)
                                    Text(achievement.description, fontSize = 11.sp, color = Color.White.copy(0.7f), textAlign = TextAlign.Center, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Footer: contact + version + copyright
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 32.dp)){
                    Text("Contact Us", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable{
                        nav.navigate(Routes.Contact)
                    }.padding(4.dp))
                    Text("Version 1.0.0", fontSize = 12.sp, color = Color.White.copy(0.5f), modifier = Modifier.padding(bottom = 4.dp))
                    Text("© 2025 BirdIsTheWordStudios Inc", fontSize = 12.sp, color = Color.White.copy(0.5f), modifier = Modifier.padding(bottom = 8.dp))
                }
            }
        }
    }
}

/**
 * Reusable section title used for "MEET THE TEAM", "OUR ACHIEVEMENTS", etc.
 */
@Composable
fun SectionTitle(text: String){
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold,  letterSpacing = 1.5.sp, modifier = Modifier.padding(bottom = 16.dp, top = 8.dp))
}

/**
 * Reusable card for large blocks of text content (e.g., "OUR STORY").
 *
 * @param title Heading text
 * @param text  Body text
 */
@Composable
fun InfoCard(title: String, text: String){
    Card(Modifier.fillMaxWidth().padding(bottom = 24.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(Color(0xFF1E293B).copy(0.95f))){
        Column(Modifier.padding(24.dp)) {
            // Title row with star icon
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)){
                Icon(Icons.Default.Star, "Story", tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.5.sp)
            }
            // Main body paragraph
            Text(text, fontSize = 14.sp, color = Color.White.copy(0.9f), lineHeight = 22.sp, textAlign = TextAlign.Justify)
        }
    }
}