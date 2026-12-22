package com.example.jappon.ui.screens.read

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jappon.R
import com.example.jappon.ui.theme.JapponTheme

@Composable
fun ReadRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
            FlippableReadCard(
                frontText = stringResource(uiState.frontTextRes),
                backText = stringResource(uiState.backTextRes),
                isFlipped = uiState.isFlipped,
                onClick = onCardClick,
                modifier = Modifier.align(Alignment.Center)
            )

            AnimatedVisibility(
                visible = uiState.hasFlippedOnce,
                enter = fadeIn(animationSpec = tween(250)) +
                    slideInVertically(animationSpec = tween(250)) { it / 2 },
                exit = fadeOut(animationSpec = tween(200)) +
                    slideOutVertically(animationSpec = tween(200)) { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Button(
                    onClick = onNextClick,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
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
                .graphicsLayer {
                    if (showBack) {
                        rotationY = 180f
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (showBack) backText else frontText,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(name = "Read Front (Initial)", showSystemUi = true)
@Composable
private fun ReadScreenFrontPreview() {
    JapponTheme(darkTheme = false) {
        ReadScreen(
            uiState = ReadUiState(),
            onBackClick = {},
            onCardClick = {},
            onNextClick = {}
        )
    }
}

@Preview(name = "Read Back (Flipped)", showSystemUi = true)
@Composable
private fun ReadScreenFlippedPreview() {
    JapponTheme(darkTheme = false) {
        ReadScreen(
            uiState = ReadUiState(
                isFlipped = true,
                hasFlippedOnce = true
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
                isFlipped = true,
                hasFlippedOnce = true
            ),
            onBackClick = {},
            onCardClick = {},
            onNextClick = {}
        )
    }
}
