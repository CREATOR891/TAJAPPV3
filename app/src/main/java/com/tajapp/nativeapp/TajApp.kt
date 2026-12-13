package com.tajapp.nativeapp

import android.app.Activity
import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tajapp.nativeapp.core.SoonScreen
import com.tajapp.nativeapp.core.TajPalettes
import com.tajapp.nativeapp.core.TajTheme
import com.tajapp.nativeapp.ui.auth.LoginScreen
import com.tajapp.nativeapp.ui.chat.ChatScreen
import com.tajapp.nativeapp.ui.home.HomeScreen
import com.tajapp.nativeapp.ui.intro.IntroScreen
import com.tajapp.nativeapp.ui.map.MapScreen
import com.tajapp.nativeapp.ui.onboarding.OnboardingScreen
import com.tajapp.nativeapp.ui.profile.ProfileScreen
import com.tajapp.nativeapp.ui.report.ReportScreen
import com.tajapp.nativeapp.ui.notifications.NotificationsScreen
import com.tajapp.nativeapp.ui.market.MarketScreen

fun soonRoute(title: String) = "soon/" + Uri.encode(title)

/** Switch between the main tabs without stacking screens. */
fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo("home") { inclusive = false }
        launchSingleTop = true
    }
}

@Composable
fun TajApp(vm: AppViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    val colors = TajPalettes.resolve(settings.paletteIndex, settings.followSystem, isSystemInDarkTheme())

    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !colors.dark
        controller.isAppearanceLightNavigationBars = !colors.dark
    }

    TajTheme(colors) {
        val nav = rememberNavController()
        var introDone by remember { mutableStateOf(false) }
        LaunchedEffect(introDone, vm.startRoute) {
            val route = vm.startRoute
            if (introDone && route != null) nav.navigate(route) { popUpTo("intro") { inclusive = true } }
        }

        Box(Modifier.fillMaxSize().background(colors.bg)) {
            NavHost(
                navController = nav,
                startDestination = "intro",
                enterTransition = { fadeIn(tween(380)) + slideInHorizontally(tween(380)) { it / 14 } },
                exitTransition = { fadeOut(tween(220)) },
                popEnterTransition = { fadeIn(tween(380)) },
                popExitTransition = { fadeOut(tween(220)) + androidx.compose.animation.slideOutHorizontally(tween(300)) { it / 14 } }
            ) {
                composable("intro") { IntroScreen(onFinished = { introDone = true }) }
                composable("onboarding") { OnboardingScreen(vm, onDone = { nav.navigate("login") }, onLogin = { nav.navigate("login") }) }
                composable("login") {
                    LoginScreen(
                        vm,
                        onBack = { nav.popBackStack() },
                        onSignedIn = { nav.navigate("home") { popUpTo(0) { inclusive = true } } }
                    )
                }
                composable("home") {
                    HomeScreen(vm, nav, onOpenSection = { if (it == "TAJ MARKET" || it == "MARKET") nav.navigate("market") else nav.navigate(soonRoute(it)) })
                }
                composable("map") { MapScreen(vm, nav) }
                composable("reports") { ReportScreen(onBack = { nav.popBackStack() }) }
                composable("notifications") { NotificationsScreen(onBack = { nav.popBackStack() }) }
                composable("market") { MarketScreen(vm, nav) }
                composable("chats") {
                    ChatScreen(null, "Сообщения", onBack = { nav.popBackStack() }, onOpenChat = { id, title -> nav.navigate("chat/$id/${Uri.encode(title)}") })
                }
                composable("chat/{conversationId}/{title}") { entry ->
                    val id = entry.arguments?.getString("conversationId")
                    val title = Uri.decode(entry.arguments?.getString("title").orEmpty())
                    ChatScreen(id, title, onBack = { nav.popBackStack() }, onOpenChat = { nextId, nextTitle -> nav.navigate("chat/$nextId/${Uri.encode(nextTitle)}") })
                }
                composable("profile") {
                    ProfileScreen(vm, nav, onSignedOut = { nav.navigate("onboarding") { popUpTo(0) { inclusive = true } } })
                }
                composable("soon/{title}") { entry ->
                    val title = Uri.decode(entry.arguments?.getString("title").orEmpty())
                    SoonScreen(title, onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
