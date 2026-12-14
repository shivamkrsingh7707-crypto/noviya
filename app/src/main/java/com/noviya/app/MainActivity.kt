package com.noviya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.screens.FocusScreen
import com.noviya.app.ui.screens.LeaderboardScreen
import com.noviya.app.ui.screens.StatsScreen
import com.noviya.app.ui.screens.StudyHubScreen
import com.noviya.app.ui.screens.SyllabusScreen
import com.noviya.app.ui.splash.LaunchSplashOverlay
import com.noviya.app.ui.theme.CyanGlow
import com.noviya.app.ui.theme.ElectricBlue
import com.noviya.app.ui.theme.IceWhite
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
            NoviyaTheme {
                NoviyaAppRoot()
            }
        }
    }
}

@Composable
fun NoviyaAppRoot(viewModel: NoviyaViewModel = viewModel()) {
    var showSplash by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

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
        Scaffold(
            containerColor = MidnightBg,
            bottomBar = {
                NavigationBar(containerColor = NavySurface) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanGlow,
                                selectedTextColor = IceWhite,
                                indicatorColor = ElectricBlue.copy(alpha = 0.24f),
                                unselectedIconColor = SlateMuted,
                                unselectedTextColor = SlateMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> FocusScreen(viewModel)
                    1 -> LeaderboardScreen(viewModel)
                    2 -> SyllabusScreen(viewModel)
                    3 -> StudyHubScreen(viewModel)
                    else -> StatsScreen(viewModel)
                }
            }
        }

        if (showSplash) {
            LaunchSplashOverlay(onFinished = { showSplash = false })
        }
    }
}
