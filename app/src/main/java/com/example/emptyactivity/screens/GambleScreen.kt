package com.example.emptyactivity.screens
// Main Code: Greg & Vlad
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalCoinsViewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.R
import com.example.emptyactivity.Routes
import com.example.emptyactivity.entities.Bird
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.helpers.Location
import com.example.emptyactivity.items.CoinDisplay
import com.example.emptyactivity.items.CoinsWithViewModel
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.sprites.SpriteFactory.renderSprite
import com.example.emptyactivity.viewModels.AuthViewModel
import kotlin.math.abs
import kotlin.random.Random

// Main Coder: Tristan

/** Comment assisted by AI
 * GambleScreen
 * ------------------
 * A full-screen composable that lets the player spend coins to roll for a new
 * unlockable bird skin using a weighted random probability system.
 *
 * Core Concepts:
 *  - Uses a coin cost (`coinsToRoll`) that is deducted through `CoinsViewModel`
 *    before starting a roll.
 *  - Renders a horizontal scrolling list of Bird instances on a Canvas, simulating
 *    a slot-machine style roll animation.
 *  - Uses weighted probabilities (`WeightedBirdColor`) so some bird colors are
 *    rarer than others, and displays their odds in the UI.
 *
 * Main Behaviors:
 *  - Uses `LaunchedEffect(isRolling)` with `withFrameNanos` to update bird physics,
 *    accelerate to a target speed, then gradually slow down until stopping.
 *  - Once the roll stops, finds the bird closest to the screen center to determine
 *    the "winning" skin (`findClosestBird`).
 *  - Checks the authenticated user's unlocked skins via `AuthViewModel` and either:
 *      • grants the new skin and updates backend state, or
 *      • shows a message if the user already owns it.
 *  - Shows error messaging when the user has insufficient coins to roll.
 *
 * UI Responsibilities:
 *  - Draw animated background and rolling birds on a Canvas.
 *  - Display current coin balance, roll button, bird odds card, and status messages.
 *  - Provide navigation controls to go back, open settings, return home, or
 *    open the library screen.
 *
 * Helper Functions:
 *  - `makeRandomBirds`            → builds the scrolling list of gamble birds.
 *  - `findClosestBird` / helpers  → determine the selected bird at roll end.
 *  - `calculatePercentage`        → formats percentage odds from weights.
 *  - `selectWeightedRandomBird`   → chooses a bird color using weighted randomness.
 */
@Composable
fun GambleScreen(authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())) {
    val nav = LocalNavController.current
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird)
    val coinsViewModel = LocalCoinsViewModel.current

    // The amount of coins needed to roll for a new skin
    val coinsToRoll = 150

    // Whether or not to show the insufficient coins error message
    var showInsufficientCoinsMessage by rememberSaveable { mutableStateOf(false) }

    // Whether or not to show a message about how the user already has the bird that they rolled
    var showAlreadyHaveBirdMessage by rememberSaveable { mutableStateOf(false) }

    // To see if the screen is currently rolling or not.
    var isRolling by rememberSaveable { mutableStateOf(false) }

    val weightedBirdColors = listOf(
        WeightedBirdColor(BirdColor.Red, 6.5),
        WeightedBirdColor(BirdColor.Blue, 3.4),
        WeightedBirdColor(BirdColor.Yellow, 0.1)
    )

    // List of all possible bird colors to roll at the moment.
    // Add more colors to this list if we add more colors later
    val possibleBirdColors: List<BirdColor> = listOf(
        BirdColor.Red,
        BirdColor.Yellow,
        BirdColor.Blue
    )

    // The amount of birds in the roll list
    // Essentially, how many birds are scrolled past when rolling.
    // Noticed an issue that laggier devices take longer to roll, thus going past
    // the end of the list, so might need to make the list longer
    val amountOfBirdsInList: Int = 19

    // Generate a list of random Birds to roll
    val birdsToRoll: SnapshotStateList<Bird> = remember { mutableStateListOf<Bird>() }

    // Context variable grabbed to get the height and width of the screen
    val displayMetrics = LocalContext.current.resources.displayMetrics

    // The height of the screen
    val screenHeight = displayMetrics.heightPixels

    // The width of the screen
    val screenWidth = displayMetrics.widthPixels

    // A list of DrawScopes used to render the birds
    var thingsToDraw by remember {
        mutableStateOf(
            listOf<DrawScope.() -> Unit>()
        )
    }

    // Keeps track of whether the rolled stopped or not, meaning stuff needs to happen after
    // the roll stopped.
    // This can NOT be !isRolling, because this variable is set to false after
    // all the logic after rolling is done, but isRolling can not go back to True.
    var stoppedRolling by rememberSaveable { mutableStateOf(false) }

    // Copied from GameScreen
    // Basically, updates and renders all the birds from the rolling
    LaunchedEffect(isRolling) {
        if (!isRolling) return@LaunchedEffect

        if (birdsToRoll.isEmpty()) {
            // Add a certain amount of birds to the list
            birdsToRoll.addAll( makeRandomBirds(
                    amountOfBirdsInList,
                    screenHeight,
                    weightedBirdColors
                )
            )
        }

        var lastTime = 0L

        // Whether or not to start slowing down the birds (reached a high enough speed)
        var shouldSlowDown = false

        while (true) {
            withFrameNanos { time ->
                if (lastTime != 0L) {
                    // Get the difference between now and the last time this was run.
                    // Basically, it compensates for lower-end machines, making everything
                    // look relatively smooth no matter how performant the machine is.
                    val deltaTime = (time - lastTime) / 1_000_000_000f // seconds

                    // Update each bird in the roll list
                    birdsToRoll.forEach { bird ->
                        bird.update(deltaTime)
                    }

                    // After the birds reach a certain velocity, make their movements slow down
                    if (birdsToRoll[0].velocity >= 750f) {
                        birdsToRoll.forEach { bird ->
                            bird.gravity = 0f

                            shouldSlowDown = true
                        }
                    }

                    // If the birds reached a high enough speed, slow them down
                    if (shouldSlowDown) {
                        birdsToRoll.forEach { bird ->
                            // I tried to play around with this number to get one that stops
                            // perfectly in the center of the bordered card, but it is very
                            // inconsistent, and this value looked good, so I kept it this way
                            bird.velocity -= 2.5f
                        }
                    }

                    // If the birds have stopped moving, it is no longer rolling.
                    if (birdsToRoll[0].velocity <= 0) {
                        isRolling = false

                        stoppedRolling = true

                        return@withFrameNanos
                    }

                    // A list to hold everything that is needed to be drawn
                    val output = mutableListOf<DrawScope.() -> Unit>()

                    // After updating each bird, now render each bird in the roll list
                    // I decided not to include both the update and render one after the other,
                    // because I think it might work weird if the update takes a bit long and not
                    // all birds are rendered at the same time because of it.
                    birdsToRoll.forEach { bird ->
                        bird.render(spriteSheet).forEach { birdThing ->
                            output += birdThing
                        }
                    }

                    // After all the birds are added to a render list, add them to the things to draw
                    thingsToDraw = output
                }

                lastTime = time
            }
        }
    }

    LaunchedEffect(stoppedRolling) {
        if(stoppedRolling) {
            // Get the closest bird to the center of the screen, which means it is the bird
            // that you got.
            val closestBird = findClosestBird(birdsToRoll, screenWidth / 2)

            // Current user is set in login no matter which option the user chose,
            // so it is not null
            val currentUser = authViewModel.currentUser().value!!

            // If the user already has this bird
            if (currentUser.unlockedSkins.containsValue(closestBird.birdColor.javaClass.name)) {
                // Show them a message about how they already have the bird.
                // If we choose to give them a different reward later, this is where it would go
                showAlreadyHaveBirdMessage = true
            } else {
                // Add the bird to the database and current user flow
                authViewModel.updateUnlockedSkins(closestBird.birdColor)
            }

            birdsToRoll.clear()

            thingsToDraw = emptyList()

            stoppedRolling = false
        } else {
            return@LaunchedEffect
        }
    }

    Box (modifier = Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()){
            renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = SpriteFactory.BG_NIGHT, UseGround = false)

            // Basically, this draws all things to draw on the canvas.
            // The things to draw for this screen are only the background
            // and the birds in the roll list
            thingsToDraw.forEach { thing ->
                thing(this)
            }
        }

        // These three composables before the Column are the things to see at the top of the screen.
        // I tried making them a Row, but then they would not align correctly.
        if (!isRolling) {
            // Button to go back
            IconButton(onClick = {
                nav.popBackStack()
            }, modifier = Modifier.padding(8.dp)) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }

        // Card to show the current coins the user has
        Card(modifier = Modifier.align(Alignment.TopCenter).padding(16.dp)){
            CoinsWithViewModel(coinsViewModel = coinsViewModel, animate = true, animationDuration = 800)
        }

        if (!isRolling) {
            // Button to go to the settings page
            IconButton(
                onClick = {
                    // Navigate to settings
                    nav.navigate(Routes.Settings)
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }


        // Column to hold the whole screen. Probably turn into a row when rotating
        Column(Modifier.padding(start = 5.dp, end = 5.dp).align(Alignment.Center)) {
            // Card that holds what you got from your roll.
            // Maybe add animation when time permits in the project.
            Card(
                Modifier.fillMaxWidth(),
                colors = cardColors(
                    containerColor = Color.White.copy(alpha = 0.5f)
                )
            ) {
                // This card is the square that defines what bird the user landed on.
                Card(
                    Modifier.width(150.dp).align(Alignment.CenterHorizontally),
                    border = BorderStroke(10.dp, Color.Black),
                    colors = cardColors(
                        containerColor = Color.White.copy(alpha = 0f)
                    )
                ) {
                    Text(
                        text = "",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                        fontSize = 100.sp
                    )
                }
            }

            if (!isRolling) {
                // Button to roll a new item
                // Changed to a clickable card because a button would not let me modify its colors.
                Card(
                    Modifier
                        .padding(10.dp)
                        .clickable {
                            showInsufficientCoinsMessage = false
                            showAlreadyHaveBirdMessage = false

                            // If the user has enough coins to roll
                            if (coinsViewModel.substractCoins(coinsToRoll)) {
                                isRolling = true
                            } else {
                                showInsufficientCoinsMessage = true
                            }
                        }
                        .align(Alignment.CenterHorizontally)
                        .width(200.dp)
                        .height(80.dp),
                    colors = cardColors(
                        containerColor = Color(0xFF4CAF50).copy(alpha = 0.5f)
                    )
                ) {
                    // Box to align the coins in the center of the card
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "TAP TO ROLL",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            CoinDisplay(coinsToRoll)
                        }
                    }
                }

                Card(
                    Modifier
                        .padding(10.dp)
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth(0.9f),
                    colors = cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    )
                ) {
                    Column(
                        Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Bird Chances",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                val scale = 3f
                                val spriteWidth = BirdColor.Red.sprite1.size.width * scale
                                val spriteHeight = BirdColor.Red.sprite1.size.height * scale
                                renderSprite(
                                    spriteSheet = spriteSheet,
                                    sprite = BirdColor.Red.sprite1,
                                    x = 0f,
                                    y = 0f,
                                    width = spriteWidth,
                                    height = spriteHeight
                                )
                            }
                            Text(
                                text = "Red Bird: ${calculatePercentage(weightedBirdColors, BirdColor.Red)}",
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                val scale = 3f
                                val spriteWidth = BirdColor.Blue.sprite1.size.width * scale
                                val spriteHeight = BirdColor.Blue.sprite1.size.height * scale
                                renderSprite(
                                    spriteSheet = spriteSheet,
                                    sprite = BirdColor.Blue.sprite1,
                                    x = 0f,
                                    y = 0f,
                                    width = spriteWidth,
                                    height = spriteHeight
                                )
                            }
                            Text(
                                text = "Blue Bird: ${calculatePercentage(weightedBirdColors, BirdColor.Blue)}",
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(40.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                val scale = 3f
                                val spriteWidth = BirdColor.Yellow.sprite1.size.width * scale
                                val spriteHeight = BirdColor.Yellow.sprite1.size.height * scale
                                renderSprite(
                                    spriteSheet = spriteSheet,
                                    sprite = BirdColor.Yellow.sprite1,
                                    x = 0f,
                                    y = 0f,
                                    width = spriteWidth,
                                    height = spriteHeight
                                )
                            }
                            Text(
                                text = "Yellow Bird: ${calculatePercentage(weightedBirdColors, BirdColor.Yellow)}",
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }

            if (showInsufficientCoinsMessage || showAlreadyHaveBirdMessage) {
                val message: String = if (showInsufficientCoinsMessage)
                    "You do not have enough coins to roll."
                else "You already own this bird."

                Text(
                    text = message,
                    color = Color.Red,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        if (!isRolling) {
            // These 2 composables are buttons that appear at the bottom of the screen. As explained
            // above, it can not be a Row since it messes up the alignments.

            // Button to go to the Main screen
            IconButton(
                onClick = {
                    nav.navigate(Routes.Main)
                },
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            ) {
                Icon(
                    Icons.Default.Home,
                    "Main"
                )
            }

            // Clickable box to go to the library screen
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        nav.navigate(Routes.Library)
                    }
                    .align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "\uD83D\uDCD6",
                    fontSize = 48.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// Method that makes a list of a random amount of birds to roll
fun makeRandomBirds(amountOfBirds: Int, screenHeight: Int, weightedBirdColors: List<WeightedBirdColor>): SnapshotStateList<Bird> {
    // Initialize a bird list to add to
    val birdList: SnapshotStateList<Bird> = mutableStateListOf<Bird>()

    // Add amountOfBirds birds to the list
    for (i in 0..amountOfBirds - 1) {
        birdList.add(
            Bird(
                // Location.x starts at 0 and goes more and more off screen for the rest
                // Location.y is at the center of the screen, just high enough to fit well
                // in the box
                Location(0f - 500f * i, (screenHeight / 2).toFloat() - 75f),
                gravity = 50f,
                jumpVelocity = 0f,
                // The "until" parameter for Random.nextInt is exclusive, so we don't need
                // to remove 1 from the size of a list even if it is an index.
                birdColor = selectWeightedRandomBird(weightedBirdColors),
                isGambleBird = true
            )
        )
    }

    return birdList
}

// Method to find the closest bird to a certain value in terms of x coordinates
fun findClosestBird(birds: List<Bird>, targetValue: Int): Bird {
    // Set the closest bird to the first bird to compare later
    var closestBird = birds[0]

    // For each bird in the list
    birds.forEach { bird ->
        // Set the closest bird to the target value to be either the current closest
        // or the current bird in the list
        closestBird = findClosestBirdToValue(closestBird, bird, targetValue)
    }

    return closestBird
}

// Method to compare 2 birds to see which is closer to a certain value in terms of x coordinates
fun findClosestBirdToValue(bird1: Bird, bird2: Bird, targetValue: Int): Bird {
    // Get the distances between the birds and the target value
    val difference1: Float = abs(targetValue - bird1.location.x)
    val difference2: Float = abs(targetValue - bird2.location.x)

    // Return which bird is closest to the value
    return if (difference1 < difference2) {
        bird1
    } else {
        bird2
    }
}

data class WeightedBirdColor(val color: BirdColor, val weight: Double)

fun calculatePercentage(weightedColors: List<WeightedBirdColor>, targetColor: BirdColor): String {
    val totalWeight = weightedColors.sumOf { it.weight }
    val colorWeight = weightedColors.find { it.color == targetColor }?.weight ?: 0.0
    val percentage = (colorWeight / totalWeight) * 100
    return "%.1f%%".format(percentage)
}

fun selectWeightedRandomBird(weightedColors: List<WeightedBirdColor>): BirdColor {
    val totalWeight = weightedColors.sumOf { it.weight }
    val randomValue = Random.nextDouble(0.0, totalWeight)

    var cumulativeWeight = 0.0
    for (weightedColor in weightedColors) {
        cumulativeWeight += weightedColor.weight
        if (randomValue <= cumulativeWeight) {
            return weightedColor.color
        }
    }

    return weightedColors.first().color
}