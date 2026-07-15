package com.dot.gallery.feature_node.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dot.gallery.core.presentation.components.NavigationBackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen() {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
                navigationIcon = { NavigationBackButton() },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Last updated: July 2026",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PrivacySection(
                title = "1. Overview",
                content = "Gallery is an open-source photo and video gallery application. We are committed to protecting your privacy and ensuring your data stays on your device."
            )

            PrivacySection(
                title = "2. Data Collection",
                content = "Gallery is designed with privacy as a core principle:\n\n" +
                    "\u2022 No data is sent to external servers. All your photos and videos stay on your device.\n" +
                    "\u2022 No analytics or tracking. The app does not collect usage statistics or personal data.\n" +
                    "\u2022 No account required. No registration, login, or account creation.\n" +
                    "\u2022 No internet required. The app works entirely offline."
            )

            PrivacySection(
                title = "3. Media Access",
                content = "To display your photos and videos, Gallery requires access to your device storage. This access is used solely to:\n\n" +
                    "\u2022 Browse and display photos and videos stored on your device.\n" +
                    "\u2022 Manage media files (move, delete, favorite, etc.).\n" +
                    "\u2022 Generate thumbnails for media preview.\n\n" +
                    "Your media is never uploaded or shared without your explicit action."
            )

            PrivacySection(
                title = "4. Vault & Security",
                content = "Gallery provides optional security features:\n\n" +
                    "\u2022 Vault allows you to hide photos and videos behind a PIN.\n" +
                    "\u2022 All vault data is stored locally on your device.\n" +
                    "\u2022 No cloud backup of vault contents is performed."
            )

            PrivacySection(
                title = "5. Notifications",
                content = "Gallery may request notification permission to inform you about:\n\n" +
                    "\u2022 Background media processing status.\n" +
                    "\u2022 Trash cleanup reminders."
            )

            PrivacySection(
                title = "6. Data Storage",
                content = "All app settings are stored locally on your device. Media metadata and favorites are stored in a local database. None of this data leaves your device."
            )

            PrivacySection(
                title = "7. Contact",
                content = "If you have questions about this Privacy Policy, please open an issue on our GitHub repository at github.com/Kaifazad/Gallery."
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PrivacySection(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
            )
        }
    }
}
