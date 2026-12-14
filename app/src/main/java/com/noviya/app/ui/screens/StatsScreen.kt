package com.noviya.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.theme.CyanGlow
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavyElevated
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted

@Composable
fun StatsScreen(viewModel: NoviyaViewModel) {
    val sessions by viewModel.focusSessions.collectAsState()
    val totalTokens by viewModel.totalTokens.collectAsState()

    val totalFocusMinutes = sessions.sumOf { it.durationMinutes }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Study Statistics",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = IceWhite
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NavyBorder),
                colors = CardDefaults.cardColors(containerColor = NavyElevated)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Focus Minutes", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                    Text(
                        "$totalFocusMinutes min",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CyanGlow
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NavyBorder),
                colors = CardDefaults.cardColors(containerColor = NavyElevated)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Tokens", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                    Text(
                        "$totalTokens",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Focus Session History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = IceWhite
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (sessions.isEmpty()) {
            Text(
                "Complete a Focus Timer session to see your history here.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMuted
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions, key = { it.id }) { session ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        colors = CardDefaults.cardColors(containerColor = NavySurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(session.subject, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                Text(
                                    "${session.durationMinutes} min focus session",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }
                            Text(
                                "+${session.tokensEarned} Tokens",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyanGlow,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
