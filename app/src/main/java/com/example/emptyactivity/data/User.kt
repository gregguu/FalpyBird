package com.example.emptyactivity.data

import com.example.emptyactivity.sealedClasses.BirdColor
// Main Coder: Tristan

/**
 * Custom class that stores the data of the user locally, and formats it for the database
 *
 * @param email The email that the user used to log in
 * @param username The username that the user wants to display on the leaderboard. It is set to "Anonymous" if the user did not set one yet.
 * @param highScore The current highest score that the user obtained while playing the game
 * @param coins The current amount of coins that the user has, obtained from playing the game and spent when gambling for new skins.
 * @param currentSkin The currently equipped bird skin
 * @param unlockedSkins A list of bird skins that the user has unlocked through gambling
 * @param soundVolume The volume for the sound that the user has set
 * @param musicVolume The volume for the music that the user has set
 */
data class User(
    var email: String = "",
    var username: String = "Anonymous",
    var highScore: Int = 0,
    var coins: Int = 0,
    var currentSkin: String = BirdColor.Red.javaClass.name,
    // I used a list before, but the "push" method to add to this list generates a random id,
    // so it could not deserialize it as a list. Then, I changed it to a map, keeping the number
    // key, but it tried deserializing it as an ArrayList, so I put an actual string as the key
    // and everything worked
    var unlockedSkins: Map<String, String> = mapOf(Pair("-----",  BirdColor.Red.javaClass.name)),
    var soundVolume: Float = 1f,
    var musicVolume: Float = 1f
)