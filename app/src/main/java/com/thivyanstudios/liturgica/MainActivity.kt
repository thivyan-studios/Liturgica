package com.thivyanstudios.liturgica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.thivyanstudios.liturgica.ui.dashboard.DashboardViewModel
import com.thivyanstudios.liturgica.ui.motion.MotionEngine
import com.thivyanstudios.liturgica.ui.navigation.AppNavigation
import com.thivyanstudios.liturgica.ui.navigation.Destination
import com.thivyanstudios.liturgica.ui.theme.LiturgicaTheme

/**
 * Main entry point of the application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiturgicaTheme {
                val backStack = rememberNavBackStack(Destination.Dashboard)
                LiturgicaApp(backStack)
            }
        }
    }
}

/**
 * Root Composable for the application.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun LiturgicaApp(backStack: NavBackStack<NavKey>) {
    val dashboardViewModel: DashboardViewModel = viewModel()
    val adaptiveStrategy = rememberListDetailSceneStrategy<NavKey>()

    SharedTransitionLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = {
                if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
            },
            transitionSpec = {
                MotionEngine.getNavigationTransition(
                    initialKey = initialState.key,
                    targetKey = targetState.key
                )
            },
            sceneStrategies = listOf(adaptiveStrategy),
            entryDecorators = listOf(
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key ->
                AppNavigation.provideNavEntry(
                    key = key,
                    backStack = backStack,
                    dashboardViewModel = dashboardViewModel,
                    sharedTransitionScope = this@SharedTransitionLayout
                )
            }
        )
    }
}
