package com.example.emptyactivity.screens

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.LocalNavController
import com.example.emptyactivity.R
import com.example.emptyactivity.Routes
import com.example.emptyactivity.factories.AuthViewModelFactory
import com.example.emptyactivity.helpers.DisplayGivenList
import com.example.emptyactivity.helpers.rememberMutableStateListOf
import com.example.emptyactivity.sealedClasses.BirdColor
import com.example.emptyactivity.sealedClasses.allBirdColors
import com.example.emptyactivity.sealedClasses.birdColorNameToBirdColor
import com.example.emptyactivity.sprites.SpriteFactory
import com.example.emptyactivity.sprites.SpriteFactory.renderBackgroundHorizontalFill
import com.example.emptyactivity.viewModels.AuthViewModel
// Main Coder: Vlad did the design, Tristan did the logic

/** Comment assisted by AI
 * LibraryScreen
 * -------------------------
 * A full-screen composable that displays all available bird skins in a responsive
 * grid, indicating which skins are locked, unlocked, or currently equipped.
 *
 * Core Concepts:
 *  - Reads the authenticated user from `AuthViewModel.currentUser()` and derives:
 *      • `unlockedSkins` from the user's stored skin IDs.
 *      • `currentSkin` to mark the equipped skin.
 *  - Builds a list of `(BirdColor, SkinStatus)` pairs for every skin in `allBirdColors`,
 *    mapping each to LOCKED, UNLOCKED, or SELECTED.
 *  - Adapts the grid density (`GridCells.Fixed`) based on screen orientation so
 *    cells stay visually consistent on portrait vs landscape devices.
 *
 * Main Behaviors:
 *  - Uses `LazyVerticalGrid` to render a scrollable cosmetic inventory grid where
 *    each cell is a `LibraryGridCell`.
 *  - Each cell shows the bird sprite and overlays:
 *      • A dark lock layer for locked skins.
 *      • A light checkmark layer for the currently selected skin.
 *  - Tapping an UNLOCKED skin triggers `SkinStatus.onClick`, which calls
 *    `authViewModel.updateCurrentSkin()` to equip it and update backend state.
 *
 * UI Responsibilities:
 *  - Render a shared game background using the sprite sheet.
 *  - Show a top app bar area with a back button and "Library" title.
 *  - Present the skin grid as the main content and a bottom button that navigates
 *    to the Gamble screen, where players can earn additional skins.
 *
 * Helper Components:
 *  - `LibraryGridCell` → Renders a single skin tile with lock/selected overlays.
 *  - `SkinStatus` enum → Encodes visual state and click behavior for each skin.
 */
@Composable
fun LibraryScreen(
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
) {
    val nav = LocalNavController.current
    val spriteSheet = ImageBitmap.imageResource(R.drawable.flappybird)
    val configuration = LocalConfiguration.current

    // The current user is set no matter what in the login screen, so it is not null
    val currentUser = authViewModel.currentUser().collectAsState().value!!

    // A list of the user's unlocked skins
    val userSkinList: MutableList<BirdColor> = mutableListOf()
    // Add the user's skins to the list
    currentUser.unlockedSkins.values.forEach {birdColorName ->
        userSkinList.add( birdColorNameToBirdColor(birdColorName) )
    }

    // The skin the user is currently using
    var currentUserSkin: BirdColor = birdColorNameToBirdColor(
        currentUser.currentSkin
    )

    // A list that holds all the bird skins in our app
    val skinsList: MutableList<Pair<BirdColor, SkinStatus>> = mutableListOf()

    // For each possible bird color
    allBirdColors.forEach { birdColor ->
        // Set the status to locked by default
        var status: SkinStatus = SkinStatus.LOCKED

        // If the user owns the bird, set the status to unlocked
        if (userSkinList.contains(birdColor)) {
            status = SkinStatus.UNLOCKED
        }

        // If the user has this color equipped, set it to the selected color
        if (birdColor == currentUserSkin) {
            status = SkinStatus.SELECTED
        }

        // Add the color to the skin list with its status
        skinsList.add(
            Pair(
                birdColor,
                status
            )
        )
    }

    // The amount of cells in a row
    var columns = GridCells.Fixed(4)

    // If the current skin changes
    LaunchedEffect(currentUser.currentSkin) {
        // Get the currently equipped skin
        currentUserSkin = birdColorNameToBirdColor(
            currentUser.currentSkin
        )

        // For each possible bird color
        allBirdColors.forEach { birdColor ->
            // Set the status to locked by default
            var status: SkinStatus = SkinStatus.LOCKED

            // If the user owns the bird, set the status to unlocked
            if (userSkinList.contains(birdColor)) {
                status = SkinStatus.UNLOCKED
            }

            // If the user has this color equipped, set it to the selected color
            if (birdColor == currentUserSkin) {
                status = SkinStatus.SELECTED
            }

            // Add the color to the skin list with its status
            skinsList.add(
                Pair(
                    birdColor,
                    status
                )
            )
        }
    }

    // Get the current screen orientation
    when (configuration.orientation) {
        // If the orientation is in landscape
        Configuration.ORIENTATION_LANDSCAPE -> {
            // Set the amount of cells per row to be bigger than in portrait mode,
            // so that the cells look around the same size
            columns = GridCells.Fixed(10)
        }
    }

    Box (modifier = Modifier.fillMaxSize()) {
        // Render the background
        Canvas(Modifier.fillMaxSize()){
            renderBackgroundHorizontalFill(spriteSheet = spriteSheet, sprite = SpriteFactory.BG_NIGHT)
        }

        Column (Modifier.fillMaxSize()) {
            Box {
                // Button to go back
                IconButton(onClick = {
                    nav.popBackStack()
                }, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    "Library",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Add all the cells to a grid
            LazyVerticalGrid(columns,
                modifier = Modifier.fillMaxSize()) {
                items(skinsList) { item ->
                    LibraryGridCell(item.first, item.second, spriteSheet, authViewModel)
                }
            }
        }

        Row (modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)) {
            // Button to go to the gambling screen
            Box(
                modifier = Modifier.size(64.dp).clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    nav.navigate(Routes.Gamble)
                }
            ) {
                Text(
                    text = "\uD83C\uDFA1",
                    fontSize = 48.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun LibraryGridCell(
    birdColor: BirdColor,
    status: SkinStatus = SkinStatus.LOCKED,
    spriteSheet: ImageBitmap,
    authViewModel: AuthViewModel
) {
    val image: Painter = SpriteFactory.getPainterForSprite(
        spriteSheet,
        birdColor.sprite1)

    var color: Color = Color.Transparent;
    var mod1: Modifier = Modifier.alpha(0f);
    var mod2: Modifier = Modifier.alpha(0f);

    if (status == SkinStatus.LOCKED) {
        color = Color.Black
        mod1 = Modifier.alpha(0.8f)
    } else if (status == SkinStatus.SELECTED) {
        color = Color.White
        mod2 = Modifier.alpha(0.8f)
    }
    
    Card(
        Modifier
            .aspectRatio(1f)
            .fillMaxSize()
            .padding(5.dp)
            .clickable {
                if (status.onClick != null) {
                    status.onClick(authViewModel, birdColor)
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.3f)
        )
    ) {
        Box (contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Image(
                painter = image,
                contentDescription = "",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(2.dp)
            )

            Card(
                Modifier
                    .aspectRatio(1f)
                    .fillMaxSize()
                    .alpha(0.5f),
                colors = CardDefaults.cardColors(
                    containerColor = color
                )) {}

            Image(
                imageVector = Icons.Default.Lock,
                contentDescription = "",
                contentScale = ContentScale.Fit,
                modifier = mod1.fillMaxSize().padding(12.dp)
            )

            Image(
                imageVector = Icons.Default.Check,
                contentDescription = "",
                contentScale = ContentScale.Fit,
                modifier = mod2.fillMaxSize().padding(12.dp)
            )
        }
    }
}

enum class SkinStatus(val displayName: String, val status: Int, val onClick: ((AuthViewModel, BirdColor) -> Unit)?) {
    LOCKED("Locked", 0, null),
    UNLOCKED("Unlocked", 1, ::onClickWithSkin),
    SELECTED("Selected", 1, null)
}

fun onClickWithSkin(authViewModel: AuthViewModel, skin: BirdColor) {
    authViewModel.updateCurrentSkin(skin)
}