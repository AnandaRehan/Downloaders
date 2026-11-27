package com.ehan.downloaders.ui

import android.content.Context
import android.Manifest
import android.os.Build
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.ehan.downloaders.ui.icons.Icons
import com.ehan.downloaders.ui.screens.AboutScreen
import com.ehan.downloaders.ui.screens.HistoriScreen
import com.ehan.downloaders.ui.screens.HomeScreen
import com.ehan.downloaders.ui.screens.MultiDownloaderContent
import com.ehan.downloaders.ui.theme.AppPalette
import com.ehan.downloaders.ui.theme.BgSoft
import com.ehan.downloaders.ui.theme.Accent
import com.ehan.downloaders.ui.theme.Accent2
import com.ehan.downloaders.ui.theme.Danger
import com.ehan.downloaders.ui.theme.Border
import com.ehan.downloaders.ui.theme.BorderStrong
import com.ehan.downloaders.ui.theme.CardBg
import com.ehan.downloaders.ui.theme.TextPrimary
import com.ehan.downloaders.ui.theme.TextMuted
import com.ehan.downloaders.ui.theme.TikTokColor
import com.ehan.downloaders.data.DownloadData
import com.ehan.downloaders.data.UraiDataModel
import com.ehan.downloaders.model.DownloadOption
import com.ehan.downloaders.model.ToastType
import com.ehan.downloaders.model.UiEvent
import com.ehan.downloaders.model.DurationToast
import com.ehan.downloaders.DownloadViewModel

object Destinations {
    const val HOME = "home"
    const val ABOUT = "about"
    const val HISTORI = "histori"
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
    downloadViewModel: DownloadViewModel,
    initialUrl: String = "",
    navController: NavHostController = rememberNavController()
) {
    val context: Context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope() // : kotlinx.coroutines.CoroutineScope
    val scrollState: ScrollState = rememberScrollState()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    var toastType: ToastType by remember { mutableStateOf(ToastType.INFO) }

    var inputText by rememberSaveable {
        mutableStateOf("")
    }
    var enabledSend by rememberSaveable {
        mutableStateOf(inputText.isNotBlank())
    }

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
            delay(125)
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

    val dataDownloader by downloadViewModel.dataDownloader.collectAsState()
    val dataDownload by downloadViewModel.currentDownload.collectAsState()
    val isRequest  by downloadViewModel.isRequest.collectAsState()

    val navItems = listOf(
        BottomNavItem(
            label = "Beranda",
            route = Destinations.HOME,
            selectedIcon = Icons.Home,
            unselectedIcon = Icons.Home
        ),
        BottomNavItem(
            label = "Histori",
            route = Destinations.HISTORI,
            selectedIcon = Icons.History,
            unselectedIcon = Icons.History
        ),
        BottomNavItem(
            label = "Tentang",
            route = Destinations.ABOUT,
            selectedIcon = Icons.Info,
            unselectedIcon = Icons.Info
        ),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val currentTitle = navItems.firstOrNull { it.route == currentRoute }?.label
        ?: "Compose Starter"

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
        containerColor = Color(0xFF0D0F17),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
                    ){
                        
                    
                        Text(
                            text = "Lashint Downnloader",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(
                            modifier = Modifier.testTag("info_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        ),
                            onClick = {
                            
                            }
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
    titleContentColor = Color.White
)
                    /** TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White
                )*/
            )
            /**
            TopAppBar(title = { Text(currentTitle) }) {
                Box(
                
                modifier = Modifier.fillMaxWidth()
                        .height(100.dp)
                        .padding(16.dp),
    contentAlignment = Alignment.Center 
            ) {
            Text(
                text = "Lashint Downloader",
                style = MaterialTheme.typography.bodyLarge
            )
            }*/
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF131622), // Warna gelap serasi dengan tema
                tonalElevation = 8.dp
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
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF38BDF8),
                            selectedTextColor = Color(0xFF38BDF8),
                            indicatorColor = Color(0xFF38BDF8).copy(alpha = 0.15f),
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF)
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
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destinations.HOME) {
                MultiDownloaderContent(
                    viewModel = viewmodel,
                    scrollState = scrollState,
                    startDownload = ::startDownload,
                    openSource = ::openSource
                )
            }
            composable(Destinations.HISTORI) {
                HistoriScreen(
                    viewModel = viewmodel,
                    //navController = navController
                )
            }
            composable(Destinations.ABOUT) {
                AboutScreen()
            }
        }
    }
}

@Composable
private fun ToastCard(message: String, type: ToastType) {
    val color = when (type) {
        ToastType.SUCCESS -> Accent
        ToastType.ERROR -> Danger
        ToastType.INFO -> Accent2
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
            .border(1.dp, BorderStrong, RoundedCornerShape(13.dp))
            .background(Color(0xF50B1324))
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
        Text(text = message, color = TextPrimary, fontSize = 12.8.sp, lineHeight = 19.sp)
    }
}