package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CrownBadgeLogo
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleSwitch
import com.example.ui.components.VirtualPointsNoticePill
import com.example.ui.theme.CardHighlight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold

@Composable
fun AuthScreen(
    onLanguageSelected: (AppLanguage) -> Unit,
    onLoginUser: (mobile: String, name: String, onError: (String) -> Unit) -> Unit,
    onLoginAdmin: (pin: String, onError: (String) -> Unit) -> Unit
) {
    val s = LocalAppStrings.current
    var isAdminTab by rememberSaveable { mutableStateOf(false) }
    var mobile by rememberSaveable { mutableStateOf("9876543210") }
    var name by rememberSaveable { mutableStateOf("") }
    var adminPin by rememberSaveable { mutableStateOf("") }
    var showPin by rememberSaveable { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Subtle atmospheric hero artwork at top
        Image(
            painter = painterResource(id = R.drawable.img_hero_crown_banner),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Crop,
            alpha = 0.55f
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            ObsidianBlack.copy(alpha = 0.7f),
                            ObsidianBlack
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with Language Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CharcoalSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, GoldBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storage,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = s.demoModeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand
                        )
                    }
                }
                LanguageToggleSwitch(
                    onLanguageSelected = onLanguageSelected,
                    testTag = "auth_language_toggle"
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            CrownBadgeLogo(size = 86.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.brandTitle,
                style = MaterialTheme.typography.displaySmall,
                color = ChampagneGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.brandTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Login Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = RoundedCornerShape(24.dp),
                color = CharcoalSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, GoldBorderStrong),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.loginWelcomeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        Text(
                            text = s.loginSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSand
                        )
                    }

                    // Segmented Tabs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, GoldBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            AuthTabChip(
                                label = s.userLoginTab,
                                icon = Icons.Filled.PhoneAndroid,
                                selected = !isAdminTab,
                                onClick = {
                                    isAdminTab = false
                                    errorMsg = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_user_login")
                            )
                            AuthTabChip(
                                label = s.adminLoginTab,
                                icon = Icons.Filled.AdminPanelSettings,
                                selected = isAdminTab,
                                onClick = {
                                    isAdminTab = true
                                    errorMsg = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_admin_login")
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = isAdminTab,
                        transitionSpec = {
                            fadeIn(spring()) togetherWith fadeOut(spring())
                        },
                        label = "auth_form"
                    ) { admin ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!admin) {
                                OutlinedTextField(
                                    value = mobile,
                                    onValueChange = { input ->
                                        mobile = input.filter { it.isDigit() }.take(10)
                                        errorMsg = null
                                    },
                                    label = { Text(s.mobileNumberLabel) },
                                    placeholder = { Text(s.mobilePlaceholder) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = ChampagneGold)
                                    },
                                    prefix = { Text("+91 ", color = ChampagneGold, fontWeight = FontWeight.Bold) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = goldTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_mobile_input")
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text(s.displayNameLabel) },
                                    placeholder = { Text(s.displayNamePlaceholder) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = MutedSand)
                                    },
                                    singleLine = true,
                                    colors = goldTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_name_input")
                                )
                                Text(
                                    text = s.demoUserHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold.copy(alpha = 0.85f)
                                )
                            } else {
                                OutlinedTextField(
                                    value = adminPin,
                                    onValueChange = { input ->
                                        adminPin = input.filter { it.isDigit() }.take(6)
                                        errorMsg = null
                                    },
                                    label = { Text(s.adminPinLabel) },
                                    placeholder = { Text(s.adminPinPlaceholder) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ChampagneGold)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPin = !showPin }) {
                                            Icon(
                                                imageVector = if (showPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = null,
                                                tint = MutedSand
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    colors = goldTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_admin_pin_input")
                                )
                                Text(
                                    text = s.demoAdminHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert
                        )
                    }

                    GoldPrimaryButton(
                        text = if (isAdminTab) s.loginAdminCta else s.loginUserCta,
                        icon = if (isAdminTab) Icons.Filled.AdminPanelSettings else Icons.Filled.PhoneAndroid,
                        onClick = {
                            errorMsg = null
                            if (!isAdminTab) {
                                onLoginUser(mobile, name) { err -> errorMsg = err }
                            } else {
                                onLoginAdmin(adminPin) { err -> errorMsg = err }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = if (isAdminTab) "admin_login_button" else "user_login_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            VirtualPointsNoticePill(
                text = s.virtualNoticeFull,
                modifier = Modifier.widthIn(max = 520.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.localStorageNotice,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AuthTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) RoyalGold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ObsidianBlack else MutedSand,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ObsidianBlack else MutedSand,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun goldTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RoyalGold,
    unfocusedBorderColor = GoldBorderSubtle,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = MutedSand,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    cursorColor = ChampagneGold,
    focusedContainerColor = CardHighlight.copy(alpha = 0.45f),
    unfocusedContainerColor = ElevatedCard.copy(alpha = 0.6f)
)
