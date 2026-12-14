package com.study.tokenapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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
import com.study.tokenapp.ui.StudyViewModel
import com.study.tokenapp.ui.screens.LeaderboardScreen
import com.study.tokenapp.ui.screens.NotesScreen
import com.study.tokenapp.ui.screens.SyllabusScreen
import com.study.tokenapp.ui.screens.TrackerScreen
import com.study.tokenapp.ui.splash.LaunchSplashOverlay
import com.study.tokenapp.ui.theme.CyanGlow
import com.study.tokenapp.ui.theme.ElectricBlue
import com.study.tokenapp.ui.theme.IceWhite
import com.study.tokenapp.ui.theme.MidnightBg
import com.study.tokenapp.ui.theme.NavySurface
import com.study.tokenapp.ui.theme.SlateMuted
import com.study.tokenapp.ui.theme.StudyTokenTheme

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyTokenTheme {
                StudyTokenAppRoot()
            }
        }
    }
}

@Composable
fun StudyTokenAppRoot(viewModel: StudyViewModel = viewModel()) {
    var showSplash by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = remember {
        listOf(
            NavTab("Tracker", Icons.Default.Timer),
            NavTab("Top 20", Icons.Default.EmojiEvents),
            NavTab("Notes", Icons.Default.Book),
            NavTab("Syllabus", Icons.Default.MenuBook)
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
                    0 -> TrackerScreen(viewModel)
                    1 -> LeaderboardScreen(viewModel)
                    2 -> NotesScreen(viewModel)
                    else -> SyllabusScreen(viewModel)
                }
            }
        }

        if (showSplash) {
            LaunchSplashOverlay(onFinished = { showSplash = false })
        }
    }
}
