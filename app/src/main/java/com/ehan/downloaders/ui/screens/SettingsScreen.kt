package com.ehan.downloaders.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ehan.downloaders.AppConfig
import com.ehan.downloaders.BuildConfig
import com.ehan.downloaders.data.TikwmAccountInfo
import com.ehan.downloaders.data.UserPreferences
import com.ehan.downloaders.ui.ApiKeyTestState
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.ui.theme.ThemeMode
import com.ehan.downloaders.util.DownloadFolder
import java.text.NumberFormat
import java.util.Locale

private enum class SettingsConfirmation {
    CLEAR_HISTORY,
    RESET_SETTINGS,
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    isFloatingRunning: Boolean,
    onToggleFloating: (Boolean) -> Unit,
    onThemeChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onMaxConcurrentChange: (Int) -> Unit,
    onDownloadFolderChange: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onTestApiKey: (String) -> Unit,
    onClearApiKeyTest: () -> Unit,
    apiKeyTestState: ApiKeyTestState,
    onClearHistory: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    var apiKeyInput by rememberSaveable { mutableStateOf(preferences.tiktokApiKey) }
    var lastStoredApiKey by rememberSaveable { mutableStateOf(preferences.tiktokApiKey) }
    var apiKeyVisible by rememberSaveable { mutableStateOf(false) }
    var showNameDialog by rememberSaveable { mutableStateOf(false) }
    var nameDraft by rememberSaveable { mutableStateOf(preferences.username) }
    var showFolderDialog by rememberSaveable { mutableStateOf(false) }
    var folderDraft by rememberSaveable { mutableStateOf(preferences.downloadSubfolder) }
    var confirmation by remember { mutableStateOf<SettingsConfirmation?>(null) }

    // Ikuti perubahan dari DataStore tanpa menimpa ketikan yang belum disimpan.
    LaunchedEffect(preferences.tiktokApiKey) {
        val stored = preferences.tiktokApiKey
        if (stored != lastStoredApiKey) {
            apiKeyInput = stored
            lastStoredApiKey = stored
        }
    }

    val hasCustomKey = preferences.tiktokApiKey.isNotBlank()
    val hasBuiltInKey = AppConfig.HAS_BUILT_IN_TIKTOK_API_KEY
    val keyStatusText = when {
        hasCustomKey -> "Kunci custom aktif"
        hasBuiltInKey -> "Menggunakan kunci bawaan aplikasi"
        else -> "Belum ada kunci API"
    }
    val keyStatusColor = when {
        hasCustomKey -> colors.primary
        hasBuiltInKey -> colors.onSurfaceVariant
        else -> colors.error
    }
    val testing = apiKeyTestState is ApiKeyTestState.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
            .padding(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Pengaturan",
                color = colors.onBackground,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Atur unduhan, API, pop-up, dan tampilan aplikasi.",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
        }

        SettingsSection(title = "Unduhan", icon = Icons.Download2) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Unduhan serentak",
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Berapa media yang boleh diunduh bersamaan. Semakin tinggi, semakin banyak koneksi yang dipakai.",
                        color = colors.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    )
                }
                Spacer(Modifier.width(10.dp))
                ConcurrentStepper(
                    value = preferences.maxConcurrentDownloads,
                    onChange = onMaxConcurrentChange,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colors.outlineVariant,
            )

            SettingsClickableRow(
                icon = Icons.Download2,
                title = "Folder penyimpanan",
                subtitle = "Downloads/${preferences.downloadSubfolder} · ketuk untuk mengubah",
                onClick = {
                    folderDraft = preferences.downloadSubfolder
                    showFolderDialog = true
                },
            )
        }

        SettingsSection(title = "API TikTok", icon = Icons.Key) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Kunci API TikWM",
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = keyStatusText,
                        color = keyStatusColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (hasCustomKey) {
                    TextButton(
                        onClick = {
                            apiKeyInput = ""
                            onClearApiKey()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(text = "Hapus custom", fontSize = 11.5.sp)
                    }
                }
            }

            Spacer(Modifier.size(7.dp))
            Text(
                text = "Pakai kunci dari dashboard TikWM agar kuota mengikuti akunmu. Kunci disimpan di perangkat dan hanya dikirim ke api.tikwmapi.com.",
                color = colors.onSurfaceVariant,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
            )

            Spacer(Modifier.size(10.dp))
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { value ->
                    apiKeyInput = value
                    onClearApiKeyTest()
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Kunci API custom", fontSize = 12.sp) },
                placeholder = {
                    Text(
                        text = if (hasBuiltInKey) {
                            "Kosongkan untuk memakai kunci bawaan"
                        } else {
                            "Tempel kunci API dari dashboard"
                        },
                        fontSize = 12.sp,
                    )
                },
                visualTransformation = if (apiKeyVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                        Icon(
                            imageVector = if (apiKeyVisible) Icons.VisibilityOff else Icons.Visibility,
                            contentDescription = if (apiKeyVisible) {
                                "Sembunyikan kunci API"
                            } else {
                                "Tampilkan kunci API"
                            },
                            modifier = Modifier.size(19.dp),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onSaveApiKey(apiKeyInput) },
                ),
            )

            Spacer(Modifier.size(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { onSaveApiKey(apiKeyInput) },
                    enabled = apiKeyInput.trim() != preferences.tiktokApiKey && !testing,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(text = "Simpan", fontSize = 12.5.sp)
                }
                OutlinedButton(
                    onClick = { onTestApiKey(apiKeyInput) },
                    enabled = !testing && (apiKeyInput.isNotBlank() || hasBuiltInKey),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (testing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(text = "Uji koneksi", fontSize = 12.5.sp)
                    }
                }
            }

            when (val state = apiKeyTestState) {
                is ApiKeyTestState.Idle -> Unit
                is ApiKeyTestState.Loading -> Unit
                is ApiKeyTestState.Success -> {
                    Spacer(Modifier.size(9.dp))
                    ApiKeyResultBanner(
                        message = accountSummary(state.account),
                        isError = false,
                    )
                }
                is ApiKeyTestState.Error -> {
                    Spacer(Modifier.size(9.dp))
                    ApiKeyResultBanner(message = state.message, isError = true)
                }
            }

            TextButton(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.TIKTOK_KEYS_URL)),
                        )
                    }
                },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Buka dashboard kunci API",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(4.dp))
                Text(text = "↗", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        SettingsSection(title = "Pop-up melayang", icon = Icons.LayersFill) {
            SettingsToggleRow(
                icon = Icons.Download,
                title = "Pop-up Melayang",
                subtitle = if (isFloatingRunning) {
                    "Aktif · deteksi link dari clipboard"
                } else {
                    "Nonaktif · aktifkan untuk unduh otomatis"
                },
                checked = isFloatingRunning,
                onCheckedChange = onToggleFloating,
            )
        }

        SettingsSection(title = "Tampilan & profil", icon = Icons.Imagesmode) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tema aplikasi",
                    color = colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Ikuti pengaturan ponsel atau pilih tampilan terang/gelap.",
                    color = colors.onSurfaceVariant,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.size(2.dp))
                ThemeSelector(
                    selected = preferences.themeMode,
                    onSelect = onThemeChange,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colors.outlineVariant,
            )

            SettingsClickableRow(
                icon = Icons.Edit,
                title = "Nama pengguna",
                subtitle = preferences.username,
                onClick = {
                    nameDraft = preferences.username
                    showNameDialog = true
                },
            )
        }

        SettingsSection(title = "Data & aplikasi", icon = Icons.Settings) {
            SettingsClickableRow(
                icon = Icons.Delete,
                title = "Hapus riwayat",
                subtitle = "Hapus semua riwayat analisa link.",
                onClick = { confirmation = SettingsConfirmation.CLEAR_HISTORY },
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = colors.outlineVariant,
            )

            SettingsClickableRow(
                icon = Icons.Refresh,
                title = "Reset pengaturan",
                subtitle = "Kembalikan tema, kunci API, folder, dan batas unduhan ke awal.",
                onClick = { confirmation = SettingsConfirmation.RESET_SETTINGS },
                destructive = true,
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = colors.outlineVariant,
            )

            SettingsInfoRow(
                icon = Icons.Info,
                title = "Versi aplikasi",
                subtitle = "${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE}) · sumber data TikWM",
            )
        }
    }

    if (showFolderDialog) {
        val normalizedFolder = DownloadFolder.normalize(folderDraft)
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Folder penyimpanan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = folderDraft,
                        onValueChange = { folderDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Subfolder") },
                        placeholder = { Text("Downloaders/TikTok") },
                        supportingText = {
                            Text(
                                text = "Contoh: Downloaders atau Downloaders/TikTok",
                                fontSize = 11.sp,
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                onDownloadFolderChange(normalizedFolder)
                                showFolderDialog = false
                            },
                        ),
                    )
                    Text(
                        text = "Lokasi: Downloads/$normalizedFolder",
                        color = colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (!DownloadFolder.isNormalized(folderDraft)) {
                        Text(
                            text = "Nama folder akan dirapikan otomatis agar aman.",
                            color = colors.onSurfaceVariant,
                            fontSize = 11.5.sp,
                        )
                    }
                    Text(
                        text = "Berlaku untuk unduhan baru. Folder dibuat otomatis.",
                        color = colors.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDownloadFolderChange(normalizedFolder)
                        showFolderDialog = false
                    },
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFolderDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Nama pengguna") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Nama") },
                    )
                    Text(
                        text = "Nama ini hanya disimpan di perangkat.",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = nameDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            onUsernameChange(trimmed)
                            showNameDialog = false
                        }
                    },
                    enabled = nameDraft.isNotBlank(),
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }

    confirmation?.let { action ->
        val isReset = action == SettingsConfirmation.RESET_SETTINGS
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = {
                Text(if (isReset) "Reset pengaturan?" else "Hapus riwayat?")
            },
            text = {
                Text(
                    if (isReset) {
                        "Tema, nama, kunci API custom, folder, dan batas unduhan akan dikembalikan ke awal. Riwayat dan berkas unduhan tidak terhapus."
                    } else {
                        "Semua riwayat analisa link akan dihapus. Tindakan ini tidak bisa dibatalkan."
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (action) {
                            SettingsConfirmation.CLEAR_HISTORY -> onClearHistory()
                            SettingsConfirmation.RESET_SETTINGS -> onResetSettings()
                        }
                        confirmation = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                ) {
                    Text(if (isReset) "Reset" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmation = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun ConcurrentStepper(
    value: Int,
    onChange: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        IconButton(
            onClick = { onChange(value - 1) },
            enabled = value > AppConfig.MIN_CONCURRENT_DOWNLOADS,
        ) {
            Icon(
                imageVector = Icons.Remove,
                contentDescription = "Kurangi unduhan serentak",
                modifier = Modifier.size(17.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = value.toString(),
                color = colors.primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        IconButton(
            onClick = { onChange(value + 1) },
            enabled = value < AppConfig.MAX_CONCURRENT_DOWNLOADS,
        ) {
            Icon(
                imageVector = Icons.Add,
                contentDescription = "Tambah unduhan serentak",
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    selected: String,
    onSelect: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ThemeMode.entries.forEach { mode ->
            val active = selected == mode.label
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(mode.label) },
                shape = RoundedCornerShape(10.dp),
                color = if (active) {
                    colors.primary.copy(alpha = 0.12f)
                } else {
                    Color.Transparent
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (active) {
                        colors.primary.copy(alpha = 0.55f)
                    } else {
                        colors.outlineVariant
                    },
                ),
            ) {
                Text(
                    text = themeLabel(mode),
                    modifier = Modifier.padding(vertical = 9.dp),
                    color = if (active) colors.primary else colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = colors.outline,
                uncheckedTrackColor = colors.surfaceVariant,
                uncheckedBorderColor = colors.outline,
            ),
        )
    }
}

@Composable
private fun SettingsClickableRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (destructive) colors.error else colors.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(19.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = if (destructive) colors.error else colors.onSurface,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
            )
        }
        Text(
            text = "›",
            color = colors.onSurfaceVariant,
            fontSize = 20.sp,
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun ApiKeyResultBanner(
    message: String,
    isError: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isError) colors.error else colors.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = if (isError) "!" else "✓",
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = message,
            color = if (isError) colors.error else colors.onSurface,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
    }
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "Sistem"
    ThemeMode.LIGHT -> "Terang"
    ThemeMode.DARK -> "Gelap"
}

private fun accountSummary(account: TikwmAccountInfo): String {
    val plan = account.planName?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "BASIC"
    val remaining = account.quotaRemaining
    val quota = account.quota
    return when {
        remaining != null && quota != null ->
            "Kunci valid · Paket $plan · sisa ${formatNumber(remaining)} dari ${formatNumber(quota)} permintaan."
        remaining != null ->
            "Kunci valid · Paket $plan · sisa ${formatNumber(remaining)} permintaan."
        else ->
            "Kunci valid · Paket $plan."
    }
}

private fun formatNumber(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(value)
