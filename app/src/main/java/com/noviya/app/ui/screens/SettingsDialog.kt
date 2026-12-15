package com.noviya.app.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.noviya.app.R
import com.noviya.app.data.local.NoviyaColorPalette
import com.noviya.app.ui.NoviyaViewModel
import com.noviya.app.ui.components.LiquidGlassCard
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavySurface
import com.noviya.app.ui.theme.SlateMuted
import kotlinx.coroutines.launch

private fun resolveWebClientId(context: Context, fallback: String): String {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId != 0) {
        val value = context.getString(resId)
        if (value.isNotBlank()) return value
    }
    return fallback
}

@Composable
fun SettingsDialog(
    viewModel: NoviyaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val theme = LocalNoviyaTheme.current

    val fallbackClientId = stringResource(R.string.google_web_client_id)
    val webClientId = resolveWebClientId(context, fallbackClientId)
    val googleEmail by viewModel.googleEmail.collectAsState()
    val authMessage by viewModel.authMessage.collectAsState()
    val animationsEnabled by viewModel.animationsEnabled.collectAsState()
    val liquidGlassEnabled by viewModel.liquidGlassEnabled.collectAsState()
    val glassIntensity by viewModel.glassIntensity.collectAsState()
    val selectedPalette by viewModel.selectedPalette.collectAsState()

    val paletteSwatchColors = mapOf(
        NoviyaColorPalette.ELECTRIC_BLUE to Color(0xFF3B82F6),
        NoviyaColorPalette.ROYAL_INDIGO to Color(0xFF6366F1),
        NoviyaColorPalette.EMERALD_TEAL to Color(0xFF10B981),
        NoviyaColorPalette.CRIMSON_NEON to Color(0xFFF43F5E),
        NoviyaColorPalette.AMBER_GOLD to Color(0xFFE59A24)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = NavySurface,
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Noviya Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = IceWhite)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SlateMuted)
                    }
                }

                // Google-Only Sign Up / Sign In
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightBorder = true) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Account (Google Only)", style = MaterialTheme.typography.titleSmall, color = theme.glow, fontWeight = FontWeight.SemiBold)
                        if (googleEmail != null) {
                            Text("Signed in: $googleEmail", style = MaterialTheme.typography.bodyMedium, color = IceWhite)
                            OutlinedButton(
                                onClick = { viewModel.signOutGoogle() },
                                border = BorderStroke(1.dp, NavyBorder)
                            ) {
                                Text("Sign Out", color = IceWhite)
                            }
                        } else {
                            Text(
                                "Sign up or sign in using your Google account to sync your Top 20 Leaderboard profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                            Button(
                                onClick = {
                                    if (!viewModel.isFirebaseConnected || webClientId.startsWith("YOUR_WEB_CLIENT_ID")) {
                                        viewModel.setAuthError(
                                            "Google Sign-In requires Firebase setup: add app/google-services.json with your Android SHA-1 & Google Auth enabled, then rebuild."
                                        )
                                        return@Button
                                    }
                                    scope.launch {
                                        val credentialManager = CredentialManager.create(context)
                                        runCatching {
                                            val googleIdOption = GetGoogleIdOption.Builder()
                                                .setFilterByAuthorizedAccounts(false)
                                                .setServerClientId(webClientId)
                                                .build()
                                            val request = GetCredentialRequest.Builder()
                                                .addCredentialOption(googleIdOption)
                                                .build()
                                            credentialManager.getCredential(context, request)
                                        }.recoverCatching { err ->
                                            if (err is NoCredentialException) {
                                                val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                                                val fallbackRequest = GetCredentialRequest.Builder()
                                                    .addCredentialOption(signInOption)
                                                    .build()
                                                credentialManager.getCredential(context, fallbackRequest)
                                            } else {
                                                throw err
                                            }
                                        }.onSuccess { result ->
                                            val cred = GoogleIdTokenCredential.createFrom(result.credential.data)
                                            viewModel.signInWithGoogleToken(cred.idToken)
                                        }.onFailure { err ->
                                            val msg = if (err is NoCredentialException) {
                                                "No Google credentials found. Ensure a Google account is signed in on this phone and your app SHA-1 is added in Firebase Console."
                                            } else {
                                                err.message ?: "Google Sign-In unavailable"
                                            }
                                            viewModel.setAuthError(msg)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.primary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Continue with Google", color = IceWhite, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        authMessage?.let { msg ->
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = theme.glow)
                        }
                    }
                }

                // Animation Toggle
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Smooth Animations", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                            Text("Turn off to remove splash & tap animations", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                        Switch(
                            checked = animationsEnabled,
                            onCheckedChange = { viewModel.setAnimationsEnabled(it) }
                        )
                    }
                }

                // Liquid Glass Effect Toggle + Slider
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Liquid Glass Effect", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                Text("Translucent cards & specular borders", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                            Switch(
                                checked = liquidGlassEnabled,
                                onCheckedChange = { viewModel.setLiquidGlassEnabled(it) }
                            )
                        }
                        if (liquidGlassEnabled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Glass Intensity", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            Slider(
                                value = glassIntensity,
                                onValueChange = { viewModel.setGlassIntensity(it) },
                                valueRange = 0.2f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = theme.glow, activeTrackColor = theme.primary)
                            )
                        }
                    }
                }

                // UI Color Changing
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("UI Accent Theme", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NoviyaColorPalette.entries.forEach { palette ->
                                val swatch = paletteSwatchColors[palette] ?: theme.primary
                                val isSelected = selectedPalette == palette
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) IceWhite else NavyBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.setColorPalette(palette) }
                                )
                            }
                        }
                        Text(selectedPalette.label, style = MaterialTheme.typography.bodySmall, color = theme.glow)
                    }
                }
            }
        }
    }
}
