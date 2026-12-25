package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.data.LauncherApp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

/**
 * Smart Launcher 6 inspired Private App Vault:
 * - First open lets user set a 4-digit PIN (stored as salted SHA-256 hash).
 * - Subsequent opens verify PIN before showing or unhiding hidden apps.
 */
@Composable
fun AuraVaultSheet(
    hasPin: Boolean,
    unlocked: Boolean,
    hiddenApps: List<LauncherApp>,
    onSetPin: (String) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onLaunchApp: (LauncherApp) -> Unit,
    onUnhideApp: (LauncherApp) -> Unit,
    onResetPin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current
    var pinInput by remember(hasPin, unlocked) { mutableStateOf("") }
    var confirmPin by remember(hasPin, unlocked) { mutableStateOf<String?>(null) }
    var errorText by remember(hasPin, unlocked) { mutableStateOf<String?>(null) }

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("vault_sheet")
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .auraGlassSurface(cornerRadius = 28.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Vault",
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("vault_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            if (!unlocked) {
                val prompt = when {
                    !hasPin && confirmPin == null -> "Set 4-digit PIN"
                    !hasPin && confirmPin != null -> "Confirm PIN"
                    else -> "Enter PIN"
                }
                Text(
                    text = errorText ?: prompt,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = if (errorText != null) palette.warning else palette.textSecondary,
                )

                // PIN Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until 4) {
                        val filled = i < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) palette.accent else Color.White.copy(alpha = 0.14f))
                                .border(
                                    width = 1.dp,
                                    color = if (filled) palette.accent else palette.glassBorder,
                                    shape = CircleShape,
                                )
                        )
                    }
                }

                // 3x4 Optical Glass Keypad
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "<"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            row.forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .testTag("vault_key_$key")
                                        .minimumInteractiveComponentSize()
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, palette.glassBorder.copy(alpha = 0.55f), CircleShape)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            errorText = null
                                            when (key) {
                                                "C" -> pinInput = ""
                                                "<" -> if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                                                else -> if (pinInput.length < 4) {
                                                    val next = pinInput + key
                                                    pinInput = next
                                                    if (next.length == 4) {
                                                        if (!hasPin) {
                                                            val first = confirmPin
                                                            if (first == null) {
                                                                confirmPin = next
                                                                pinInput = ""
                                                            } else if (first == next) {
                                                                onSetPin(next)
                                                                pinInput = ""
                                                                confirmPin = null
                                                            } else {
                                                                errorText = "PINs didn't match"
                                                                confirmPin = null
                                                                pinInput = ""
                                                            }
                                                        } else {
                                                            val ok = onVerifyPin(next)
                                                            if (!ok) {
                                                                errorText = "Wrong PIN"
                                                                pinInput = ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (key == "<") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 20.sp,
                                            ),
                                            color = if (key == "C") palette.textSecondary else palette.textPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Unlocked Hidden Apps list
                if (hiddenApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Long-press any app → Hide in Vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(hiddenApps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable { onLaunchApp(app) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AuraAppBadge(app = app, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(app.category.label, style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
                                }
                                IconButton(
                                    onClick = { onUnhideApp(app) },
                                    modifier = Modifier.testTag("vault_unhide_${app.packageName}"),
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = "Unhide app", tint = palette.accent, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .testTag("vault_reset_pin")
                        .minimumInteractiveComponentSize()
                        .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                        .clickable { onResetPin() }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Change PIN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}
