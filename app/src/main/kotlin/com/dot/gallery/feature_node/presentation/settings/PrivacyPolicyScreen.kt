/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dot.gallery.core.presentation.components.NavigationBackButton
import com.dot.gallery.ui.theme.isDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBackClick: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val isDark = isDarkTheme()
    val cardBg = if (isDark) Color(0xFF161619) else Color(0xFFFFFFFF)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
                navigationIcon = { NavigationBackButton(forcedAction = onBackClick) },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp + paddingValues.calculateTopPadding(),
                bottom = 32.dp + paddingValues.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pill header badge
            item(key = "policy_pill") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isDark) Color(0xFF242429) else Color(0xFFEBEBF0))
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "100% Offline · Zero Data Collection",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Section 1
            item(key = "policy_section_1") {
                PolicyCard(
                    title = "1. Introduction & Core Philosophy",
                    content = "Thank you for using Gallery. We believe that your personal photos, videos, and memories belong exclusively to you.\n\nGallery is built from the ground up as a 100% offline, privacy-first media gallery. The application operates entirely locally on your device. We do not collect, transmit, sell, or monitor your personal information, photos, videos, or device usage under any circumstances.",
                    cardBg = cardBg
                )
            }

            // Section 2
            item(key = "policy_section_2") {
                PolicyCard(
                    title = "2. Zero Internet Permission (100% Offline)",
                    content = "Gallery has no network access. The application's Android manifest explicitly removes all internet and network permissions (INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE).\n\nBecause the app lacks network capabilities, it is technically impossible for Gallery to transmit your photos, videos, or metadata to external servers, cloud providers, or third parties.",
                    cardBg = cardBg
                )
            }

            // Section 3
            item(key = "policy_section_3") {
                PolicyCard(
                    title = "3. Data Collection & Analytics",
                    content = "• Personal Data: We collect zero personal information (no names, emails, phone numbers, or accounts).\n\n• Media & Files: Your photos and videos remain stored strictly on your device. We do not copy, upload, or sync your media anywhere.\n\n• Analytics & SDKs: Gallery contains zero trackers, zero analytics SDKs, and zero telemetry.\n\n• Advertisements: Gallery contains no ads and no advertising frameworks.",
                    cardBg = cardBg
                )
            }

            // Section 4
            item(key = "policy_section_4") {
                PolicyCard(
                    title = "4. Device Permissions & Scoped Storage",
                    content = "Gallery requests only the permissions necessary to function as an on-device media manager:\n\n• Media Access (READ_MEDIA_IMAGES / VIDEO): Required on Android 13+ to discover, display, and organize your local photos and videos through standard Scoped MediaStore.\n\n• EXIF Location (ACCESS_MEDIA_LOCATION): Allows you to view geographical coordinates locally within the photo info sheet. This data never leaves your device.\n\n• Trash Management (MANAGE_MEDIA): Allows seamless photo trashing and recovery without repetitive system confirmation popups.\n\n• Vibration: Direct hardware tactile feedback for touch gestures and selections.",
                    cardBg = cardBg
                )
            }

            // Section 5
            item(key = "policy_section_5") {
                PolicyCard(
                    title = "5. Encrypted Vault Security",
                    content = "The built-in Vault allows you to secure sensitive photos and videos behind biometric authentication or a custom PIN.\n\n• AES-256 GCM: Vaulted media is encrypted at rest using industry-standard AES-256 GCM encryption.\n\n• Local Keystore: Encryption keys are protected locally inside the Android hardware Keystore.\n\n• Full Isolation: Vaulted items are hidden from system indexing and invisible to other applications.",
                    cardBg = cardBg
                )
            }

            // Section 6
            item(key = "policy_section_6") {
                PolicyCard(
                    title = "6. Children's Privacy (COPPA) & Contact",
                    content = "Gallery does not collect, store, or solicit any personal information from anyone, including children under 13.\n\nDeveloper: Kaif Azad\nEmail: itzkaifazad@gmail.com\nPackage: com.kaifazad.gallery\nRepository: https://github.com/Kaifazad/Gallery",
                    cardBg = cardBg
                )
            }

            // Footer
            item(key = "policy_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val cleanVersion = com.dot.gallery.BuildConfig.VERSION_NAME.removeSuffix("-debug").removeSuffix("-staging")
                    Text(
                        text = "Version $cleanVersion · 100% Offline & Secure",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "🇮🇳 Made in India · ❤️ Crafted in Kolkata",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PolicyCard(
    title: String,
    content: String,
    cardBg: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .padding(20.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 22.sp
        )
    }
}
