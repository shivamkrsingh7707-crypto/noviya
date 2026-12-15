package com.noviya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.screens.FocusScreen
import com.noviya.app.ui.screens.LeaderboardScreen
import com.noviya.app.ui.screens.SettingsDialog
import com.noviya.app.ui.screens.StatsScreen
import com.noviya.app.ui.screens.StudyHubScreen
import com.noviya.app.ui.screens.SyllabusScreen
import com.noviya.app.ui.splash.LaunchSplashOverlay
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.MidnightBg
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.NoviyaTheme
import com.noviya.app.ui.theme.SlateMuted

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NoviyaViewModel = viewModel()
            val palette by viewModel.selectedPalette.collectAsState()
            val animationsEnabled by viewModel.animationsEnabled.collectAsState()
            val liquidGlassEnabled by viewModel.liquidGlassEnabled.collectAsState()
            val glassIntensity by viewModel.glassIntensity.collectAsState()

            NoviyaTheme(
                palette = palette,
                animationsEnabled = animationsEnabled,
                liquidGlassEnabled = liquidGlassEnabled,
                glassIntensity = glassIntensity
            ) {
                NoviyaAppRoot(viewModel)
            }
        }
    }
}

@Composable
fun NoviyaAppRoot(viewModel: NoviyaViewModel) {
    val theme = LocalNoviyaTheme.current
    val totalTokens by viewModel.totalTokens.collectAsState()
    var showSplash by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshUsageAndSync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val tabs = remember {
        listOf(
            NavTab("Focus", Icons.Default.Timer),
            NavTab("Top 20", Icons.Default.EmojiEvents),
            NavTab("Syllabus", Icons.Default.MenuBook),
            NavTab("Hub", Icons.Default.Book),
            NavTab("Stats", Icons.Default.BarChart)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        com.noviya.app.ui.components.AmbientLiquidBackdrop(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    com.noviya.app.ui.components.LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 26.dp,
                        highlightBorder = true
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Noviya",
                                    color = IceWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = androidx.compose.ui.unit.TextUnit(18f, androidx.compose.ui.unit.TextUnitType.Sp)
                                )
                                Text(
                                    "  •  $totalTokens Tokens",
                                    color = theme.glow,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp)
                                )
                            }
                            IconButton(
                                onClick = { showSettings = true },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = IceWhite)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    com.noviya.app.ui.components.LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 30.dp,
                        highlightBorder = true,
                        elevation = 16.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val isSelected = selectedTab == index
                                com.noviya.app.ui.components.LiquidGlassCard(
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                    cornerRadius = 22.dp,
                                    highlightBorder = isSelected,
                                    elevation = if (isSelected) 6.dp else 0.dp,
                                    onClick = { selectedTab = index }
                                ) {
                                    androidx.compose.foundation.layout.Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isSelected) theme.primary.copy(alpha = 0.28f)
                                                else androidx.compose.ui.graphics.Color.Transparent
                                            )
                                            .padding(vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (isSelected) theme.glow else SlateMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            tab.label,
                                            color = if (isSelected) IceWhite else SlateMuted,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = androidx.compose.ui.unit.TextUnit(11f, androidx.compose.ui.unit.TextUnitType.Sp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (theme.animationsEnabled) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tabTransition"
                    ) { tab ->
                        when (tab) {
                            0 -> FocusScreen(viewModel)
                            1 -> LeaderboardScreen(viewModel)
                            2 -> SyllabusScreen(viewModel)
                            3 -> StudyHubScreen(viewModel)
                            else -> StatsScreen(viewModel)
                        }
                    }
                } else {
                    when (selectedTab) {
                        0 -> FocusScreen(viewModel)
                        1 -> LeaderboardScreen(viewModel)
                        2 -> SyllabusScreen(viewModel)
                        3 -> StudyHubScreen(viewModel)
                        else -> StatsScreen(viewModel)
                    }
                }
            }
        }

        if (showSettings) {
            SettingsDialog(viewModel = viewModel, onDismiss = { showSettings = false })
        }

        if (showSplash) {
            LaunchSplashOverlay(onFinished = { showSplash = false })
        }
    }
}
