package com.vijayai.studio

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vijayai.studio.core.designsystem.Bg
import com.vijayai.studio.core.designsystem.VijayTheme
import com.vijayai.studio.core.i18n.AppLanguage
import com.vijayai.studio.features.ai.AiSettingsScreen
import com.vijayai.studio.features.dashboard.DashboardScreen
import com.vijayai.studio.features.onboarding.OnboardingScreen
import com.vijayai.studio.features.settings.SettingsScreen
import com.vijayai.studio.features.splash.SplashScreen
import kotlinx.coroutines.launch
import java.util.Locale

private object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val AI_SETTINGS = "ai_settings"
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
}

@Composable
fun VijayAppRoot(graph: AppGraph) {
    val snapshot by graph.settings.snapshot.collectAsStateWithLifecycle(initialValue = null)
    val current = snapshot
    if (current == null) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Bg)
        )
        return
    }

    val language = AppLanguage.fromCode(current.language)
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val configuration = remember(language.code, baseConfiguration) {
        Configuration(baseConfiguration).apply {
            setLocale(Locale(language.code))
        }
    }
    val localizedContext = remember(language.code, baseContext) {
        baseContext.createConfigurationContext(configuration)
    }

    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration
    ) {
        VijayTheme {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg)
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onReady = { onboardingDone ->
                            val target = if (onboardingDone) Routes.DASHBOARD else Routes.ONBOARDING
                            navController.navigate(target) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        language = language,
                        onLanguageChange = { lang ->
                            scope.launch { graph.settings.setLanguage(lang.code) }
                        },
                        onStart = {
                            scope.launch { graph.settings.setOnboardingDone(true) }
                            navController.navigate(Routes.AI_SETTINGS)
                        }
                    )
                }

                composable(Routes.AI_SETTINGS) {
                    AiSettingsScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.DASHBOARD) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            }
                        },
                        onContinue = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.DASHBOARD) {
                    val live by graph.settings.snapshot.collectAsStateWithLifecycle(initialValue = current)
                    DashboardScreen(
                        snapshot = live,
                        onOpenAi = { navController.navigate(Routes.AI_SETTINGS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                    )
                }

                composable(Routes.SETTINGS) {
                    val live by graph.settings.snapshot.collectAsStateWithLifecycle(initialValue = current)
                    SettingsScreen(
                        snapshot = live,
                        onBack = { navController.popBackStack() },
                        onOpenAi = { navController.navigate(Routes.AI_SETTINGS) },
                        onLanguageChange = { lang ->
                            scope.launch { graph.settings.setLanguage(lang.code) }
                        },
                        onDeleteAll = {
                            scope.launch {
                                graph.vault.deleteKey()
                                graph.settings.clearAll()
                            }
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
