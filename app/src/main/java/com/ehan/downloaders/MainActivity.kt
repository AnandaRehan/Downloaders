package com.ehan.downloaders

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.rememberSelectionState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ehan.downloaders.ui.theme.ThemeMode
import com.ehan.downloaders.ui.MainViewModel
import com.ehan.downloaders.ui.App
import com.ehan.downloaders.ui.theme.DownloadersTheme
import com.ehan.downloaders.data.DownloadDatabase

class MainActivity : ComponentActivity() {
    private val viewmodel: MainViewModel by viewModels {
        MainViewModel.provideFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DownloadDatabase.getDatabase(this)
        val sharedLink = intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()

        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            val userPreferences by viewmodel.userPreferences.collectAsStateWithLifecycle(
                lifecycleOwner = lifecycleOwner
            )

            val isDark = when (userPreferences.themeMode) {
                ThemeMode.LIGHT.label -> false
                ThemeMode.DARK.label -> true
                else -> isSystemInDarkTheme()
            }

            DownloadersTheme(darkTheme = isDark) {
                val downloadViewModel: DownloadViewModel = viewModel(
                    factory = DownloadViewModelFactory(
                        downloadDao = database.downloadDao()
                    )
                )

                Surface(
                    modifier = Modifier
                      .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    /**Text(
                        text = "chhohhonnotototocoto",
                        style = MaterialTheme.typography.headlineMedium,
                    )*/
                    
                    App(
                        viewmodel = viewmodel,
                        downloadViewModel = downloadViewModel,
                        initialUrl = sharedLink
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxWidth()) { innerPadding ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .border(width = 2.dp, color = Color.Blue)
                ) {
                    Text(
                       text = stringResource(R.string.app_name),
                       style = MaterialTheme.typography.headlineMedium,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .border(width = 2.dp, color = Color.Blue)
                ) {
                    Text(
                       text = stringResource(R.string.app_name),
                       style = MaterialTheme.typography.headlineMedium,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .border(width = 2.dp, color = Color.Blue)
                ) {
                    Text(
                       text = stringResource(R.string.app_name),
                       style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    DownloadersTheme {
        MainScreen()
    }
}
