package com.anas.sunbatteries.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anas.sunbatteries.ui.auth.AuthViewModel
import com.anas.sunbatteries.ui.theme.AppTheme
import com.anas.sunbatteries.ui.theme.ThemePreference

@Composable
fun AccountContent(
    authViewModel: AuthViewModel,
    userDisplayName: String?,
    userEmail: String?,
    userUid: String,
    solarGold: Color,
    buttonBrush: Brush,
    onTrackOrdersClick: () -> Unit
) {
    val localUser by authViewModel.localUser.collectAsState(initial = null)
    val context   = LocalContext.current
    val currentTheme = ThemePreference.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // ── Avatar ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(solarGold.copy(alpha = 0.1f))
                .border(2.dp, solarGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("👤", fontSize = 38.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = localUser?.name ?: userDisplayName ?: "Client Profile",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = localUser?.email ?: userEmail ?: "",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // ── Account info card ────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                AccountInfoItem(label = "Mobile Number",    value = localUser?.phoneNumber ?: "Not provided")
                DividerLine()
                AccountInfoItem(label = "Delivery Address", value = localUser?.address ?: "Not provided")
                DividerLine()
                AccountInfoItem(label = "User UID",         value = userUid)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── My Orders Card ────────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .clickable { onTrackOrdersClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Orders",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Track status and view order history",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = "Track →",
                    color = solarGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Theme selector card ──────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Appearance",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = solarGold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "App Theme",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Three-option row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionButton(
                        label     = "Light",
                        icon      = Icons.Default.LightMode,
                        selected  = currentTheme == AppTheme.LIGHT,
                        solarGold = solarGold,
                        modifier  = Modifier.weight(1f),
                        onClick   = { ThemePreference.save(context, AppTheme.LIGHT) }
                    )
                    ThemeOptionButton(
                        label     = "Dark",
                        icon      = Icons.Default.DarkMode,
                        selected  = currentTheme == AppTheme.DARK,
                        solarGold = solarGold,
                        modifier  = Modifier.weight(1f),
                        onClick   = { ThemePreference.save(context, AppTheme.DARK) }
                    )
                    ThemeOptionButton(
                        label     = "System",
                        icon      = Icons.Default.SettingsBrightness,
                        selected  = currentTheme == AppTheme.SYSTEM,
                        solarGold = solarGold,
                        modifier  = Modifier.weight(1f),
                        onClick   = { ThemePreference.save(context, AppTheme.SYSTEM) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Sign out ─────────────────────────────────────────────────────
        Button(
            onClick = { authViewModel.signOut() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(buttonBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SIGN OUT",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF121212)
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    solarGold: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg     = if (selected) solarGold.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
    val border = if (selected) solarGold else MaterialTheme.colorScheme.outline
    val tint   = if (selected) solarGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, border, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = bg,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = tint
            )
        }
    }
}

@Composable
fun AccountInfoItem(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    )
}
