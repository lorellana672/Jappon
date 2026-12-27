package com.example.jappon.ui.screens.read

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jappon.R
import com.example.jappon.data.KanjiEntry
import com.example.jappon.ui.theme.JapponTheme

@Composable
fun ReadRoute(
    sessionId: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReadViewModel = viewModel(factory = ReadViewModel.factory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) {
        viewModel.startNewSessionIfNeeded(sessionId)
    }

    ReadScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onCardClick = viewModel::onCardClick,
        onNextClick = viewModel::onNextClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadScreen(
    uiState: ReadUiState,
    onBackClick: () -> Unit,
    onCardClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.action_read)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (uiState.entries.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.read_progress,
                                uiState.currentIndex + 1,
                                uiState.entries.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            val currentEntry = uiState.currentEntry
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.loadFailed -> {
                    Text(
                        text = stringResource(R.string.read_load_error),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                currentEntry == null -> {
                    Text(
                        text = stringResource(R.string.read_empty_list),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    key(currentEntry) {
                        FlippableReadCard(
                            frontText = currentEntry.kanji,
                            backText = currentEntry.furigana,
                            isFlipped = uiState.isFlipped,
                            onClick = onCardClick,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    val isFilled = uiState.hasFlippedOnce
                    val containerColor by animateColorAsState(
                        targetValue = if (isFilled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(durationMillis = 250),
                        label = "next_button_container_color"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isFilled) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 250),
                        label = "next_button_content_color"
                    )

                    Button(
                        onClick = onNextClick,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 320.dp)
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor
                        ),
                        border = if (isFilled) {
                            null
                        } else {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        elevation = if (isFilled) {
                            ButtonDefaults.buttonElevation()
                        } else {
                            null
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.action_next),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlippableReadCard(
    frontText: String,
    backText: String,
    isFlipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )
    val showBack = rotation > 90f

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (showBack) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp,
            pressedElevation = 6.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    if (showBack) {
                        rotationY = 180f
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (showBack) backText else frontText,
                style = if (showBack) {
                    MaterialTheme.typography.headlineLarge
                } else {
                    MaterialTheme.typography.displayMedium
                },
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

private val previewEntries = listOf(
    KanjiEntry(kanji = "毎年", furigana = "まいとし/まいねん"),
    KanjiEntry(kanji = "外国人", furigana = "がいこくじん")
)

@Preview(name = "Read Front (Kanji)", showSystemUi = true)
@Composable
private fun ReadScreenFrontPreview() {
    JapponTheme(darkTheme = false) {
        ReadScreen(
            uiState = ReadUiState(
                entries = previewEntries,
                currentIndex = 0,
                isLoading = false
            ),
            onBackClick = {},
            onCardClick = {},
            onNextClick = {}
        )
    }
}

@Preview(name = "Read Back (Furigana)", showSystemUi = true)
@Composable
private fun ReadScreenFlippedPreview() {
    JapponTheme(darkTheme = false) {
        ReadScreen(
            uiState = ReadUiState(
                entries = previewEntries,
                currentIndex = 0,
                isFlipped = true,
                hasFlippedOnce = true,
                isLoading = false
            ),
            onBackClick = {},
            onCardClick = {},
            onNextClick = {}
        )
    }
}

@Preview(
    name = "Read Flipped Dark",
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ReadScreenDarkPreview() {
    JapponTheme(darkTheme = true) {
        ReadScreen(
            uiState = ReadUiState(
                entries = previewEntries,
                currentIndex = 0,
                isFlipped = true,
                hasFlippedOnce = true,
                isLoading = false
            ),
            onBackClick = {},
            onCardClick = {},
            onNextClick = {}
        )
    }
}
