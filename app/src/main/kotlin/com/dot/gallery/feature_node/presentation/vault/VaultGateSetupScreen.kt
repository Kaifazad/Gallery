package com.dot.gallery.feature_node.presentation.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.presentation.components.NavigationBackButton
import com.dot.gallery.core.presentation.components.SetupWizard
import com.dot.gallery.feature_node.presentation.util.rememberAppBottomSheetState
import com.dot.gallery.feature_node.presentation.vault.components.VaultPasswordSetupSheet
import com.dot.gallery.feature_node.presentation.vault.utils.GateMode
import com.dot.gallery.feature_node.presentation.vault.utils.VaultPasswordManager
import com.dot.gallery.ui.core.Icons
import com.dot.gallery.ui.core.icons.Encrypted
import com.dot.gallery.ui.theme.isDarkTheme
import kotlinx.coroutines.launch

@Composable
fun VaultGateSetupScreen(
    onBack: (() -> Unit)? = null,
    onNone: () -> Unit,
    onDeviceSecurity: () -> Unit,
    onCustomComplete: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val customSetupSheetState = rememberAppBottomSheetState()
    val isDark = isDarkTheme()
    val borderColor = if (isDark) Color(0xFF282828) else Color(0xFFE4E4E4)
    val cardBg = if (isDark) Color(0xFF18181A) else Color(0xFFF7F7FA)

    Box(modifier = Modifier.fillMaxSize()) {
        SetupWizard(
            icon = Icons.Encrypted,
            stepTag = "Step 3 of 3 • Security Gate",
            title = stringResource(R.string.vault_gate_setup_title),
            subtitle = stringResource(R.string.vault_gate_setup_subtitle),
            bottomBar = {},
            content = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GateModeCard(
                        icon = MaterialIcons.Rounded.LockOpen,
                        title = stringResource(R.string.vault_gate_none),
                        subtitle = "Open directly without asking for authentication on entrance",
                        borderColor = borderColor,
                        cardBg = cardBg,
                        isDark = isDark,
                        onClick = {
                            scope.launch {
                                VaultPasswordManager.setGateMode(context, GateMode.NONE)
                                onNone()
                            }
                        }
                    )

                    GateModeCard(
                        icon = MaterialIcons.Rounded.Fingerprint,
                        title = stringResource(R.string.vault_gate_device),
                        subtitle = "Biometric fingerprint, face recognition, or system PIN",
                        borderColor = borderColor,
                        cardBg = cardBg,
                        isDark = isDark,
                        isRecommended = true,
                        onClick = {
                            scope.launch {
                                VaultPasswordManager.setGateMode(context, GateMode.DEVICE)
                                onDeviceSecurity()
                            }
                        }
                    )

                    GateModeCard(
                        icon = MaterialIcons.Rounded.Key,
                        title = stringResource(R.string.vault_gate_custom),
                        subtitle = "Dedicated PIN, pattern, or alphanumeric secret key",
                        borderColor = borderColor,
                        cardBg = cardBg,
                        isDark = isDark,
                        onClick = {
                            scope.launch { customSetupSheetState.show() }
                        }
                    )
                }
            }
        )

        if (onBack != null) {
            NavigationBackButton(
                modifier = Modifier.statusBarsPadding(),
                forcedAction = onBack
            )
        }
    }

    VaultPasswordSetupSheet(
        state = customSetupSheetState,
        onSecretSet = { type, secret ->
            scope.launch {
                VaultPasswordManager.setGateMode(context, GateMode.CUSTOM)
                VaultPasswordManager.setPassword(
                    context,
                    VaultPasswordManager.GATE_UUID,
                    secret,
                    type
                )
                onCustomComplete()
            }
        }
    )
}

@Composable
private fun GateModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    borderColor: Color,
    cardBg: Color,
    isDark: Boolean,
    isRecommended: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = if (isRecommended) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isDark) Color(0xFF222224) else Color(0xFFEAEAEE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isRecommended) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "RECOMMENDED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = MaterialIcons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}
