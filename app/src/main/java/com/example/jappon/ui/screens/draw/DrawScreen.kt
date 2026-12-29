package com.example.jappon.ui.screens.draw

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jappon.R
import com.example.jappon.data.KanjiEntry
import com.example.jappon.ui.theme.JapponTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private val CLEAR_ALL_HOLD_DURATION = 3.seconds

@Composable
fun DrawRoute(
    sessionId: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrawViewModel = viewModel(factory = DrawViewModel.factory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) {
        viewModel.startNewSessionIfNeeded(sessionId)
    }

    DrawScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onHintClick = viewModel::onHintClick,
        onStrokeFinished = viewModel::onStrokeFinished,
        onUndoLastStroke = viewModel::onUndoLastStroke,
        onClearAllStrokes = viewModel::onClearAllStrokes,
        onPrimaryActionClick = viewModel::onPrimaryActionClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawScreen(
    uiState: DrawUiState,
    onBackClick: () -> Unit,
    onHintClick: () -> Unit,
    onStrokeFinished: (List<Offset>) -> Unit,
    onUndoLastStroke: () -> Unit,
    onClearAllStrokes: () -> Unit,
    onPrimaryActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.action_draw)) },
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
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Text(
                                    text = currentEntry.furigana,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                DrawingCanvasCard(
                                    hintText = currentEntry.kanji,
                                    showHint = uiState.isHintVisible,
                                    strokes = uiState.strokes,
                                    onStrokeFinished = onStrokeFinished
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    key(uiState.currentIndex, currentEntry) {
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = uiState.isRevealed,
                                            enter = fadeIn(animationSpec = tween(220)),
                                            exit = fadeOut(animationSpec = tween(150))
                                        ) {
                                            Text(
                                                text = currentEntry.kanji,
                                                style = MaterialTheme.typography.displaySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onHintClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_hint),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                EraseHoldButton(
                                    enabled = uiState.hasStrokes,
                                    onUndoLastStroke = onUndoLastStroke,
                                    onClearAllStrokes = onClearAllStrokes,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                )
                            }

                            Button(
                                onClick = onPrimaryActionClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(
                                    text = stringResource(
                                        if (uiState.isRevealed) {
                                            R.string.action_next
                                        } else {
                                            R.string.action_reveal
                                        }
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EraseHoldButton(
    enabled: Boolean,
    onUndoLastStroke: () -> Unit,
    onClearAllStrokes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val holdProgress = remember { Animatable(0f) }

    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnUndo by rememberUpdatedState(onUndoLastStroke)
    val currentOnClearAll by rememberUpdatedState(onClearAllStrokes)

    val shape = RoundedCornerShape(16.dp)
    val label = stringResource(R.string.action_erase)

    Surface(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .semantics {
                role = Role.Button
                onClick(label = label) {
                    if (currentEnabled) {
                        currentOnUndo()
                        true
                    } else {
                        false
                    }
                }
                onLongClick(label = label) {
                    if (currentEnabled) {
                        currentOnClearAll()
                        true
                    } else {
                        false
                    }
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()

                    if (!currentEnabled) {
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    var clearedAll = false
                    val progressJob = coroutineScope.launch {
                        holdProgress.snapTo(0f)
                        holdProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = CLEAR_ALL_HOLD_DURATION.inWholeMilliseconds.toInt(),
                                easing = LinearEasing
                            )
                        )
                    }
                    val clearJob = coroutineScope.launch {
                        delay(CLEAR_ALL_HOLD_DURATION)
                        clearedAll = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnClearAll()
                    }

                    val up = waitForUpOrCancellation()

                    clearJob.cancel()
                    progressJob.cancel()
                    coroutineScope.launch { holdProgress.snapTo(0f) }

                    if (up != null && !clearedAll) {
                        currentOnUndo()
                    }
                }
            },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (holdProgress.value > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(holdProgress.value)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun DrawingCanvasCard(
    hintText: String,
    showHint: Boolean,
    strokes: List<List<Offset>>,
    onStrokeFinished: (List<Offset>) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStroke = remember { mutableStateListOf<Offset>() }
    val currentOnStrokeFinished by rememberUpdatedState(onStrokeFinished)
    val inkColor = MaterialTheme.colorScheme.onSurface

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        activeStroke.clear()
                        activeStroke.add(down.position)
                        down.consume()

                        var pointerId = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == pointerId }
                                ?: event.changes.firstOrNull()
                                ?: break

                            if (!change.pressed) {
                                break
                            }

                            pointerId = change.id
                            val previous = activeStroke.lastOrNull()
                            if (previous == null || (change.position - previous).getDistance() >= 2f) {
                                activeStroke.add(change.position)
                            }
                            change.consume()
                        }

                        if (activeStroke.isNotEmpty()) {
                            currentOnStrokeFinished(activeStroke.toList())
                            activeStroke.clear()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (showHint) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = hintText,
                        maxLines = 1,
                        style = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        ),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 24.sp,
                            maxFontSize = 200.sp,
                            stepSize = 2.sp
                        )
                    )
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeStyle = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )

                strokes.forEach { stroke ->
                    drawSmoothStroke(stroke, inkColor, strokeStyle)
                }

                if (activeStroke.isNotEmpty()) {
                    drawSmoothStroke(activeStroke, inkColor, strokeStyle)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    points: List<Offset>,
    color: androidx.compose.ui.graphics.Color,
    strokeStyle: Stroke
) {
    if (points.isEmpty()) return

    if (points.size == 1) {
        drawCircle(
            color = color,
            radius = strokeStyle.width / 2f,
            center = points.first()
        )
        return
    }

    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size - 1) {
            val midX = (points[i].x + points[i + 1].x) / 2f
            val midY = (points[i].y + points[i + 1].y) / 2f
            quadraticTo(points[i].x, points[i].y, midX, midY)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(path = path, color = color, style = strokeStyle)
}

private val previewEntries = listOf(
    KanjiEntry(kanji = "日本", furigana = "にほん"),
    KanjiEntry(kanji = "毎年", furigana = "まいとし/まいねん")
)

@Preview(name = "Draw Empty (Default)", showSystemUi = true)
@Composable
private fun DrawScreenEmptyPreview() {
    JapponTheme(darkTheme = false) {
        DrawScreen(
            uiState = DrawUiState(
                entries = previewEntries,
                currentIndex = 0,
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}

@Preview(name = "Draw Revealed (Compare)", showSystemUi = true)
@Composable
private fun DrawScreenRevealedPreview() {
    JapponTheme(darkTheme = false) {
        DrawScreen(
            uiState = DrawUiState(
                entries = previewEntries,
                currentIndex = 0,
                isRevealed = true,
                strokes = listOf(
                    listOf(
                        Offset(200f, 180f),
                        Offset(200f, 520f),
                        Offset(430f, 520f),
                        Offset(430f, 180f),
                        Offset(200f, 180f)
                    )
                ),
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}

@Preview(name = "Draw With Hint & Stroke", showSystemUi = true)
@Composable
private fun DrawScreenHintPreview() {
    JapponTheme(darkTheme = false) {
        DrawScreen(
            uiState = DrawUiState(
                entries = previewEntries,
                currentIndex = 0,
                isHintVisible = true,
                strokes = listOf(
                    listOf(
                        Offset(200f, 180f),
                        Offset(200f, 520f),
                        Offset(430f, 520f),
                        Offset(430f, 180f),
                        Offset(200f, 180f)
                    )
                ),
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}

@Preview(name = "Draw Hint (1 Kanji)", showSystemUi = true)
@Composable
private fun DrawScreenSingleKanjiHintPreview() {
    JapponTheme(darkTheme = false) {
        DrawScreen(
            uiState = DrawUiState(
                entries = listOf(KanjiEntry(kanji = "山", furigana = "やま")),
                currentIndex = 0,
                isHintVisible = true,
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}

@Preview(name = "Draw Hint (5 Chars)", showSystemUi = true)
@Composable
private fun DrawScreenLongHintPreview() {
    JapponTheme(darkTheme = false) {
        DrawScreen(
            uiState = DrawUiState(
                entries = listOf(KanjiEntry(kanji = "出かけます", furigana = "でかけます")),
                currentIndex = 0,
                isHintVisible = true,
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}

@Preview(
    name = "Draw Dark",
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DrawScreenDarkPreview() {
    JapponTheme(darkTheme = true) {
        DrawScreen(
            uiState = DrawUiState(
                entries = previewEntries,
                currentIndex = 0,
                isLoading = false
            ),
            onBackClick = {},
            onHintClick = {},
            onStrokeFinished = {},
            onUndoLastStroke = {},
            onClearAllStrokes = {},
            onPrimaryActionClick = {}
        )
    }
}
