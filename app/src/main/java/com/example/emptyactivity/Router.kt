package com.example.emptyactivity
// Main Code: Greg
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.emptyactivity.factories.CoinsViewModelFactory
import com.example.emptyactivity.factories.SoundViewModelFactory
import com.example.emptyactivity.gameplay.GameViewModel
import com.example.emptyactivity.gameplay.viewmodels.GameScoreViewModel
import com.example.emptyactivity.screens.AboutUsScreen
import com.example.emptyactivity.screens.ContactScreen
import com.example.emptyactivity.screens.GambleScreen
import com.example.emptyactivity.screens.GameOverScreen
import com.example.emptyactivity.screens.LoginScreen
import com.example.emptyactivity.screens.GameScreen
import com.example.emptyactivity.screens.LeaderboardScreen
import com.example.emptyactivity.screens.LibraryScreen
import com.example.emptyactivity.screens.MainScreen
import com.example.emptyactivity.screens.RegisterScreen
import com.example.emptyactivity.screens.SettingsScreen
import com.example.emptyactivity.factories.GameScoreViewModelFactory
import com.example.emptyactivity.viewModels.CoinsViewModel
import com.example.emptyactivity.viewModels.SoundViewModel

val LocalNavController = compositionLocalOf<NavHostController> { error("Nav controller missing ") }
val LocalCoinsViewModel = compositionLocalOf<CoinsViewModel> { error("CoinsViewModel is missing")}

val LocalGameScoreViewModel = compositionLocalOf<GameScoreViewModel> { error("GameScoreViewModel is missing")}

object Routes {
    const val Main = "MainScreenRoute"
    const val Settings = "SettingsScreenRoute"
    const val Gamble = "GambleScreenRoute" // feel free to change to whatever
    const val AboutUs = "AboutUsScreenRoute" // feel free to change to whatever
    const val Game = "GameScreenRoute"
    const val Register = "RegisterScreenRoute"
    const val Login = "LoginScreenRoute"
    const val GameOver = "GameOverScreenRoute"
    const val Leaderboard = "LeaderboardScreen"
    const val Library = "LibraryScreen"
    const val Contact = "ContactScreenRoute"
    const val Pause = "PauseScreenRoute"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Router(modifier: Modifier = Modifier){
    val nav = rememberNavController()
    val context = LocalContext.current
    val gameViewModel: GameViewModel = viewModel()
    val gameScoreViewModel: GameScoreViewModel = viewModel(factory = GameScoreViewModelFactory())
    val coinsViewModel: CoinsViewModel = viewModel(factory = CoinsViewModelFactory())
    val soundViewModel: SoundViewModel = viewModel(factory = SoundViewModelFactory(context))

    CompositionLocalProvider(LocalNavController provides nav, LocalCoinsViewModel provides coinsViewModel, LocalGameScoreViewModel provides gameScoreViewModel) {
        NavHost(navController = nav, startDestination = Routes.Login, modifier = modifier.fillMaxSize()){
            composable(Routes.Main){MainScreen()}
            composable(Routes.Settings){ SettingsScreen(soundViewModel = soundViewModel) }
            composable(Routes.Pause){ SettingsScreen(soundViewModel = soundViewModel, enableLogin = false) }
            composable(Routes.Gamble) { GambleScreen() }
            composable(Routes.AboutUs) { AboutUsScreen() }
            composable(Routes.Register) { RegisterScreen() }
//            composable(Routes.Login) { LoginScreen() }
            composable (
                route = "${Routes.Login}?username={username}&password={password}",
                deepLinks = listOf(navDeepLink { uriPattern = "falppybird://game?username={username}&password={password}" }),
                arguments = listOf(navArgument("username"){
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                },
                    navArgument("password"){
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = true
                    })
            ) {
                    backStackEntry -> LoginScreen(
                        prefilledUsername = backStackEntry.arguments?.getString("username"),
                        prefilledPassword = backStackEntry.arguments?.getString("password")
                    )
            }
            composable(Routes.Game) { GameScreen(
                gameViewModel = gameViewModel,
                gameScoreViewModel = gameScoreViewModel,
                soundViewModel = soundViewModel
            ) }
            composable(Routes.GameOver) { GameOverScreen() }
            composable(
                route = "${Routes.Leaderboard}?placement={placement}",
                deepLinks = listOf(navDeepLink {uriPattern = "falppybird://leaderboard?placement={placement}"}),
                arguments = listOf(navArgument("placement") {
                    type = NavType.StringType
                    defaultValue = null
                    nullable = true
                })
            ) {
                backStackEntry -> LeaderboardScreen(
                backStackEntry.arguments?.getString("placement")
                )
            }
            composable(Routes.Library) { LibraryScreen() }
            composable(Routes.Contact) { ContactScreen() }
        }
    }
}
