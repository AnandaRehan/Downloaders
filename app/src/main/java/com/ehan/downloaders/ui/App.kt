package com.ehan.downloaders.ui

import android.content.Context
import android.Manifest
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.ehan.downloaders.R
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.ui.screens.AboutScreen
import com.ehan.downloaders.ui.screens.ActiveDownloadBanner
import com.ehan.downloaders.ui.screens.DownloadsScreen
import com.ehan.downloaders.ui.screens.GalleryScreen
import com.ehan.downloaders.ui.screens.HistoriScreen
import com.ehan.downloaders.ui.screens.HomeScreen
import com.ehan.downloaders.ui.screens.SettingsScreen
import com.ehan.downloaders.ui.screens.MultiDownloaderContent
import com.ehan.downloaders.ui.theme.AppPalette
import com.ehan.downloaders.data.DownloadItem
import com.ehan.downloaders.data.Providers
import com.ehan.downloaders.data.UraiDataModel
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.ProviderInfo
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.service.FloatingDownloaderService
import com.ehan.downloaders.GalleryViewModel

object Destinations {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val HISTORI = "histori"
    const val GALLERY = "gallery"
    const val UNDUHAN = "unduhan"
}

private data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    viewmodel: MainViewModel,
    galleryViewModel: GalleryViewModel,
    initialUrl: String = "",
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current // : android.content.Context
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope() // : kotlinx.coroutines.CoroutineScope

    val scrollState = rememberScrollState() // : androidx.compose.foundation.ScrollState
    val snackbarHostState = remember { SnackbarHostState() } // : androidx.compose.material3.SnackbarHostState
    var toastType: ToastType by remember { mutableStateOf(ToastType.INFO) }
    var showProviders by rememberSaveable { mutableStateOf(false) } // : Boolean

    var inputText by rememberSaveable {
        mutableStateOf("")
    } // : String
    var enabledSend by rememberSaveable {
        mutableStateOf(inputText.isNotBlank())
    } // : Boolean

    LaunchedEffect(Unit) {
        viewmodel.events.collect { event ->
            toastType = event.type
            when (val d = event.duration) {
                is DurationToast.Snackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        withDismissAction = event.withDismissAction,
                        duration = d.value,
                    )
                }
                is DurationToast.Millis -> {
                    launch {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            withDismissAction = true,
                            duration = SnackbarDuration.Indefinite,
                        )
                    }
                    delay(d.value)
                    snackbarHostState.currentSnackbarData?.dismiss()
                }
                else -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        withDismissAction = event.withDismissAction,
                        duration = SnackbarDuration.Short,
                    )
                }
            }
            delay(125L)
        }
    }
    LaunchedEffect(initialUrl) {
        if (initialUrl.isNotBlank()) viewmodel.seedUrl(initialUrl)
    }

    val requestNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Unduhan tetap berjalan walau izin ditolak. */ }

    val userPreferences by viewmodel.userPreferences.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner
    )
    val apiKeyTestState by viewmodel.apiKeyTestState.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner,
    )

    val allDownloads by viewmodel.downloads.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner,
    )
    val activeDownloads = allDownloads.filter { it.isActive }

    val isFloatingRunning by FloatingDownloaderService.isServiceRunning.collectAsStateWithLifecycle(
        lifecycleOwner = lifecycleOwner
    )
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        FloatingDownloaderService.start(context)
    }

    // Minta izin notifikasi hanya jika belum diberikan, lalu jalankan layanan pop-up.
    val startFloatingService: () -> Unit = {
        val needsNotificationPermission =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED

        if (needsNotificationPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            FloatingDownloaderService.start(context)
        }
    }

    // Saat aplikasi dibuka, nyalakan pop-up otomatis jika layanan belum berjalan.
    // Hanya dilakukan jika izin hamparan sudah ada; kalau belum, pengguna tetap
    // diarahkan lewat tombol di Pengaturan. Penanda ini mencegah layanan dinyalakan
    // ulang setelah pengguna mematikannya pada sesi yang sama.
    var autoStartFloatingChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isFloatingRunning) {
        if (!autoStartFloatingChecked) {
            autoStartFloatingChecked = true
            if (!isFloatingRunning && FloatingDownloaderService.canDrawOverlays(context)) {
                startFloatingService()
            }
        }
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (FloatingDownloaderService.canDrawOverlays(context)) {
            Toast.makeText(context, "Izin hamparan aktif! Memulai pop-up...", Toast.LENGTH_SHORT).show()
            startFloatingService()
        } else {
            Toast.makeText(context, "Izin hamparan layar belum diberikan", Toast.LENGTH_SHORT).show()
        }
    }

    val onToggleFloating: (Boolean) -> Unit = { shouldEnable ->
        if (shouldEnable) {
            if (!FloatingDownloaderService.canDrawOverlays(context)) {
                showOverlayPermissionDialog = true
            } else {
                startFloatingService()
            }
        } else {
            FloatingDownloaderService.stop(context)
        }
    }

    val navItems = listOf(
        BottomNavItem(
            label = "Beranda",
            route = Destinations.HOME,
            selectedIcon = Icons.HomeFill,
            unselectedIcon = Icons.Home,
        ),
        BottomNavItem(
            label = "Gallery",
            route = Destinations.GALLERY,
            selectedIcon = Icons.ImagesmodeFill,
            unselectedIcon = Icons.Imagesmode,
        ),
        BottomNavItem(
            label = "Unduhan",
            route = Destinations.UNDUHAN,
            selectedIcon = Icons.Download2Fill,
            unselectedIcon = Icons.Download2,
        ),
        BottomNavItem(
            label = "Pengaturan",
            route = Destinations.SETTINGS,
            selectedIcon = Icons.SettingsFill,
            unselectedIcon = Icons.Settings,
        ),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val currentTitle = navItems.firstOrNull { it.route == currentRoute }?.label
        ?: "Compose Starter"

    val palette = AppPalette.current()

    LaunchedEffect(key1 = true) {
        viewmodel.navigationEvent.collectLatest { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun startDownload(option: DownloadOption) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewmodel.download(context, option)
    }

    fun openSource(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
            .onFailure { viewmodel.notify(UiEvent(
                message = "Tidak bisa membuka halaman asli.", type = ToastType.ERROR,
            )) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            when {
                (currentDestination?.hierarchy?.any { it.route == Destinations.HOME } == true) || (currentRoute == Destinations.HOME) -> {
                    TopAppBar(
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    modifier = Modifier.testTag("info_button"),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledContainerColor = Color.Transparent,
                                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    onClick = {
                                        showProviders = true
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Info,
                                        contentDescription = "Info"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    )
                }
                (currentDestination?.hierarchy?.any { it.route == Destinations.GALLERY } == true) || (currentRoute == Destinations.GALLERY) -> {
                    TopAppBar(
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Gallery",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    )
                }
                (currentDestination?.hierarchy?.any { it.route == Destinations.SETTINGS } == true) || (currentRoute == Destinations.SETTINGS) -> {
                }
            }

/**
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lashint Downnloader",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(
                            modifier = Modifier.testTag("info_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        ),
                            onClick = { showProviders = true }
                        ) {
                            Icon(
                                imageVector = Icons.Info,
                                contentDescription = "Info"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )*/
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                navItems.forEach { item ->
                    val isSelected = (currentDestination?.hierarchy?.any { it.route == item.route } == true) || (currentRoute == item.route)

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                navController.navigate(item.route) {
                                    // Kembali ke rute awal agar tumpukan layar tidak menumpuk
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true // Simpan posisi scroll halaman sebelumnya
                                    }
                                    launchSingleTop = true // Hindari duplikat halaman saat tab aktif diklik lagi
                                    restoreState = true // Kembalikan posisi scroll halaman tujuan
                                }
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (item.route == Destinations.UNDUHAN &&
                                        activeDownloads.isNotEmpty()
                                    ) {
                                        Badge {
                                            Text(
                                                text = if (activeDownloads.size > 9) {
                                                    "9+"
                                                } else {
                                                    activeDownloads.size.toString()
                                                },
                                            )
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            }
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
      /*  floatingActionButton = {
            if (currentRoute != Destinations.ABOUT) {
                FloatingActionButton(onClick = { downloadViewModel.currentDownloadChangeNull() }) {
                    Icon(Icons.Delete, contentDescription = "Hapus")
                }
            }
        },*/
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                ToastCard(message = data.visuals.message, type = toastType)
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = Destinations.HOME,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(Destinations.HOME) {
                    MultiDownloaderContent(
                        viewModel = viewmodel,
                        scrollState = scrollState,
                        startDownload = ::startDownload,
                        openSource = ::openSource
                    )
                }
                composable(Destinations.GALLERY) {
                    GalleryScreen(
                        vm = galleryViewModel,
                        //navController = navController
                    )
                }
                composable(Destinations.UNDUHAN) {
                    DownloadsScreen(viewModel = viewmodel)
                }
                composable(Destinations.SETTINGS) {
                    SettingsScreen(
                        preferences = userPreferences,
                        isFloatingRunning = isFloatingRunning,
                        onToggleFloating = onToggleFloating,
                        onThemeChange = viewmodel::setThemeMode,
                        onUsernameChange = viewmodel::setUsername,
                        onMaxConcurrentChange = viewmodel::setMaxConcurrentDownloads,
                        onDownloadFolderChange = viewmodel::setDownloadSubfolder,
                        onSaveApiKey = viewmodel::setTiktokApiKey,
                        onClearApiKey = viewmodel::clearTiktokApiKey,
                        onTestApiKey = viewmodel::testTikwmApiKey,
                        onClearApiKeyTest = viewmodel::clearApiKeyTestState,
                        apiKeyTestState = apiKeyTestState,
                        onClearHistory = viewmodel::clearHistory,
                        onResetSettings = viewmodel::resetToDefaults,
                    )
                }
            }

            if (activeDownloads.isNotEmpty() && currentRoute != Destinations.UNDUHAN) {
                ActiveDownloadBanner(
                    tasks = activeDownloads,
                    onClick = {
                        navController.navigate(Destinations.UNDUHAN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
    }

    if (showProviders) {
        ModalBottomSheet(onDismissRequest = { showProviders = false }) {
            ProvidersSheet()
        }
    }

    if (showOverlayPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermissionDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.LayersFill,
                    contentDescription = null,
                    tint = palette.iconActive,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Izin Hamparan Layar Diperlukan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Agar pop-up bubble downloader dapat melayang di atas aplikasi lain (seperti TikTok atau YouTube) dan otomatis mengunduh link dari papan klip tanpa membuka aplikasi, aktifkan izin 'Tampilkan di atas aplikasi lain' di pengaturan ponsel.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOverlayPermissionDialog = false
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        overlayPermissionLauncher.launch(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.iconActive)
                ) {
                    Text("Buka Pengaturan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showOverlayPermissionDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ProvidersSheet() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Sumber yang didukung",
            color = colors.onSurface,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Tempel tautan dari layanan ini di kolom atas.",
            color = colors.onSurfaceVariant,
            fontSize = 12.5.sp,
        )
        Providers.list.chunked(2).forEach { chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                chunk.forEach { provider ->
                    ProviderTile(
                        provider = provider,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (chunk.size < 2) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProviderTile(provider: ProviderInfo, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(14.dp))
            .background(colors.surface)
            .alpha(if (provider.enabled) 1f else 0.5f)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                val icon = Providers.iconRes(provider.id)
                if (icon != null) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = Providers.initial(provider.id),
                        color = colors.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = provider.name,
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = if (provider.enabled) "Tersedia" else "Segera",
                    color = colors.onSurfaceVariant,
                    fontSize = 11.sp,
                )
            }
        }
    }
}



@Composable
private fun ToastCard(message: String, type: ToastType) {
    val colorScheme = MaterialTheme.colorScheme
    val color = when (type) {
        ToastType.ERROR -> colorScheme.error
        else -> colorScheme.primary
    }
    val glyph = when (type) {
        ToastType.SUCCESS -> "✓"
        ToastType.ERROR -> "!"
        ToastType.INFO -> "i"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
            .clip(RoundedCornerShape(13.dp))
            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(13.dp))
            .background(colorScheme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = glyph, color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Text(text = message, color = colorScheme.onSurface, fontSize = 12.8.sp, lineHeight = 19.sp)
    }
}
