# FalpyBird

A Flappy Bird style game for Android, built with Kotlin and Jetpack Compose. Tap to fly between the pipes, earn coins, unlock new bird colors and try to get on the leaderboard.

Made as a team assignment at John Abbott College (fall 2025) by **Gregory Guzman**, **Vladyslav Ponomarchuk** and **Tristan Raymond**. This is my copy of our team repo ([Tristoon1/FalpyBird](https://github.com/Tristoon1/FalpyBird)), shared here with the team's OK.

## Why we made it

The assignment was to build a full Android app with modern UI patterns, so we picked a game everybody knows and focused on everything around it: accounts, saved progress, a leaderboard and an in-game shop. It's meant to be a quick, replayable game you can pick up for a few minutes, and for us it was practice with Compose, navigation, view models and Firebase in a team.

## Features

- **Accounts**: register and log in with Firebase Authentication
- **The game**: tap to flap, pipes scroll by, hitboxes for the bird and pipes, score counter and a game over screen
- **Leaderboard**: top 10 scores, stored in the Firebase Realtime Database
- **Coins and unlocks**: earn coins while playing and spend them on rolls for new bird colors, then pick your bird in the library
- **Settings**: music and sound effects on or off
- **About and contact screens**

## Tech

- Kotlin, Jetpack Compose, Material 3
- Navigation Compose for moving between screens
- ViewModels with factories
- Firebase Authentication and Realtime Database

```
app/src/main/java/com/example/emptyactivity/
├── screens/       login, register, main, game, game over, leaderboard, library, shop, settings, about, contact
├── gameplay/      game loop and score view models
├── entities/      bird and pipes
├── viewModels/    auth, coins, sound
├── repositories/  Firebase auth
├── helpers/       hitboxes, sprites, layout helpers
└── ui/theme/      colors and fonts
```

## Running it

1. Open the project in Android Studio and let Gradle sync.
2. Add your own `app/google-services.json` from a Firebase project with Authentication and Realtime Database turned on. Ours isn't included in this public copy.
3. Pick an emulator or a phone and press Run.

## Team

We worked with GitHub issues and pull requests (the templates are in `.github/`).

My part: the gameplay and game screen, the shop, coins and bird library, and part of the leaderboard.

- Gregory Guzman ([@gregguu](https://github.com/gregguu))
- Vladyslav Ponomarchuk ([@ponomarchuk-vladyslav](https://github.com/ponomarchuk-vladyslav))
- Tristan Raymond ([@Tristoon1](https://github.com/Tristoon1))
