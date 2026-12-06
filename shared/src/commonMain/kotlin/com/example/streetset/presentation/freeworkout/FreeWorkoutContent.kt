package com.example.streetset.presentation.freeworkout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Square
import com.example.streetset.presentation.training.components.FinishedPhase
import com.example.streetset.presentation.training.components.VolumeSheet
import com.example.streetset.presentation.training.components.volumeIcon
import com.example.streetset.ui.components.ActionButton
import com.example.streetset.ui.components.BOTTOM_BAR_HEIGHT
import com.example.streetset.ui.components.BottomBar
import com.example.streetset.ui.components.ConfirmSheet
import com.example.streetset.ui.components.TopBar
import com.example.streetset.ui.components.TopBarDefaults
import com.example.streetset.ui.components.training.EmomPhase
import com.example.streetset.ui.components.training.EmomUiState
import com.example.streetset.ui.components.training.HoldPhase
import com.example.streetset.ui.components.training.MetronomePhase
import com.example.streetset.ui.components.training.MetronomeUiState
import com.example.streetset.ui.components.training.ProtocolSetupPanel
import com.example.streetset.ui.components.training.RestPhase
import com.example.streetset.ui.theme.AppTheme
import com.example.streetset.ui.theme.LocalAppColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Every interaction the free workout screen needs.
 *
 * Grouping them keeps [FreeWorkoutContent] stateless (and trivially previewable)
 * while the screen wires them to [FreeWorkoutViewModel].
 */
internal data class FreeWorkoutActions(
    val onToolClick: (FreeWorkoutTool) -> Unit = {},
    /** Leaves the screen, discarding the current workout (after confirmation). */
    val onExit: () -> Unit = {},
    val onStart: () -> Unit = {},
    val onAdjustRest: (Int) -> Unit = {},
    val onSetRest: (Int) -> Unit = {},
    val onAdjustHold: (Int) -> Unit = {},
    val onSetHold: (Int) -> Unit = {},
    val onAdjustRounds: (Int) -> Unit = {},
    val onSetRounds: (Int) -> Unit = {},
    val onAdjustBpm: (Int) -> Unit = {},
    val onSetBpm: (Int) -> Unit = {},
    val onAdjustRunningRest: (Int) -> Unit = {},
    val onAgain: () -> Unit = {},
    val onStopTool: () -> Unit = {},
    /** Ends the whole workout and opens the finish/notes screen. */
    val onFinish: () -> Unit = {},
    val onNotesChange: (String) -> Unit = {},
    /** Saves the notes and leaves the screen. */
    val onSaveAndExit: () -> Unit = {},
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun FreeWorkoutContent(
    uiState: FreeWorkoutUiState,
    actions: FreeWorkoutActions,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    volume: Int = 100,
    onVolumeChange: (Int) -> Unit = {},
    onVolumeChangeFinished: () -> Unit = {},
) {
    val colors = LocalAppColors.current
    val scrollState = rememberScrollState()

    val stage = uiState.stage
    val isFinished = stage is FreeWorkoutStage.Finished

    var showExitConfirm by remember { mutableStateOf(false) }
    var showFinishConfirm by remember { mutableStateOf(false) }
    var showVolume by remember { mutableStateOf(false) }

    val requestBack: () -> Unit = {
        if (isFinished) actions.onSaveAndExit() else showExitConfirm = true
    }

    // System back is handled by Voyager's nested navigator (same as the training
    // screen), so it pops this screen instead of being swallowed here.

    // A new tool/stage always starts at the top so the body is fully visible.
    LaunchedEffect(stage) {
        scrollState.scrollTo(0)
    }

    val bottomInset = BOTTOM_BAR_HEIGHT

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (isFinished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .statusBarsPadding(),
            ) {
                Spacer(modifier = Modifier.height(TopBarDefaults.Height + 8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                ) {
                    FinishedPhase(
                        sessionTitle = uiState.sessionName.ifBlank { "Free workout" },
                        startedAtMillis = uiState.startedAtMillis,
                        finishedAtMillis = uiState.finishedAtMillis,
                        elapsedSeconds = uiState.elapsedSeconds.toLong(),
                        setsCompleted = 0,
                        totalReps = 0,
                        volumeKg = 0.0,
                        notes = uiState.notes,
                        onNotesChange = actions.onNotesChange,
                        modifier = Modifier.fillMaxSize(),
                        showMetrics = false,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .statusBarsPadding(),
            ) {
                Spacer(modifier = Modifier.height(TopBarDefaults.Height + 8.dp))

                WorkoutTimerRow(elapsedSeconds = uiState.elapsedSeconds)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp),
                ) {
                    ToolSelector(
                        selected = uiState.activeTool,
                        onSelect = actions.onToolClick,
                        modifier = Modifier.padding(top = 16.dp),
                    )

                    AnimatedContent(
                        targetState = stage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        transitionSpec = {
                            fadeIn(tween(220)).togetherWith(fadeOut(tween(160)))
                        },
                        label = "free_workout_body",
                    ) { target ->
                        when (target) {
                            is FreeWorkoutStage.Configure -> ConfigureContent(
                                tool = target.tool,
                                config = uiState.config,
                                actions = actions,
                            )

                            is FreeWorkoutStage.Running -> RunningContent(
                                running = uiState.running,
                                actions = actions,
                            )

                            FreeWorkoutStage.Finished -> Box(modifier = Modifier)
                        }
                    }

                    Spacer(modifier = Modifier.height(bottomInset))
                }
            }
        }

        TopBar(
            title = "Free workout",
            showBack = true,
            onBackClick = requestBack,
            actionIcon = volumeIcon(volume),
            onActionClick = { showVolume = true },
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        FreeWorkoutBottomBar(
            stage = stage,
            toolCompleted = uiState.toolCompleted,
            onFinishClick = { showFinishConfirm = true },
            actions = actions,
            hazeState = hazeState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
        )
    }

    ConfirmSheet(
        visible = showExitConfirm,
        title = "Leave free workout?",
        message = "You'll lose your current free workout progress if you leave now.",
        confirmText = "Leave",
        isDestructive = true,
        onConfirm = {
            showExitConfirm = false
            actions.onExit()
        },
        onDismiss = { showExitConfirm = false },
    )

    ConfirmSheet(
        visible = showFinishConfirm,
        title = "Finish workout?",
        message = "Are you sure you want to finish this workout?",
        confirmText = "Finish",
        onConfirm = {
            showFinishConfirm = false
            actions.onFinish()
        },
        onDismiss = { showFinishConfirm = false },
    )

    VolumeSheet(
        visible = showVolume,
        volume = volume,
        onVolumeChange = onVolumeChange,
        onVolumeChangeFinished = onVolumeChangeFinished,
        onDismiss = { showVolume = false },
    )
}

// region Timer

@Composable
private fun WorkoutTimerRow(
    elapsedSeconds: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "TIMER",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
                color = colors.textTertiary,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = formatElapsed(elapsedSeconds),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = (-1.5).sp,
                color = colors.textPrimary,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(0.5.dp)
                .background(colors.textTertiary.copy(alpha = 0.25f)),
        )
    }
}

// endregion

// region Tool selector

private val ToolSelectorOrder = listOf(
    FreeWorkoutTool.REST,
    FreeWorkoutTool.HOLD,
    FreeWorkoutTool.EMOM,
    FreeWorkoutTool.METRONOME,
)

@Composable
private fun ToolSelector(
    selected: FreeWorkoutTool?,
    onSelect: (FreeWorkoutTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(22.dp)

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.5f), shape)
            .padding(4.dp),
    ) {
        ToolSelectorOrder.forEach { tool ->
            ToolTab(
                tool = tool,
                selected = selected == tool,
                onClick = { onSelect(tool) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ToolTab(
    tool: FreeWorkoutTool,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    val visual = tool.visual()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(18.dp)

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "tool_tab_scale",
    )
    val background by animateColorAsState(
        targetValue = if (selected) visual.accent.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(180),
        label = "tool_tab_background",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) visual.accent.copy(alpha = 0.45f) else Color.Transparent,
        animationSpec = tween(180),
        label = "tool_tab_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) visual.accent else colors.textSecondary,
        animationSpec = tween(180),
        label = "tool_tab_content",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(64.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp),
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = tool.title,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = tool.title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// endregion

// region Configure

@Composable
private fun ConfigureContent(
    tool: FreeWorkoutTool,
    config: FreeWorkoutConfig,
    actions: FreeWorkoutActions,
    modifier: Modifier = Modifier,
) {
    val visual = tool.visual()

    when (tool) {
        FreeWorkoutTool.REST -> ProtocolSetupPanel(
            visual = visual,
            valueText = config.restSeconds.toString(),
            unitLabel = "SECONDS",
            decrementLabel = "Decrease rest by 30 seconds",
            incrementLabel = "Increase rest by 30 seconds",
            onDecrement = { actions.onAdjustRest(-FreeWorkoutDefaults.RestStepSeconds) },
            onIncrement = { actions.onAdjustRest(FreeWorkoutDefaults.RestStepSeconds) },
            onStart = actions.onStart,
            modifier = modifier,
            subtitle = "Time to recover between efforts",
            presets = listOf(30, 60, 120, 300),
            presetLabel = ::formatSecondsShort,
            onPresetClick = actions.onSetRest,
        )

        FreeWorkoutTool.HOLD -> ProtocolSetupPanel(
            visual = visual,
            valueText = config.holdSeconds.toString(),
            unitLabel = "SECONDS",
            decrementLabel = "Decrease hold by 15 seconds",
            incrementLabel = "Increase hold by 15 seconds",
            onDecrement = { actions.onAdjustHold(-FreeWorkoutDefaults.HoldStepSeconds) },
            onIncrement = { actions.onAdjustHold(FreeWorkoutDefaults.HoldStepSeconds) },
            onStart = actions.onStart,
            modifier = modifier,
            subtitle = "Time an isometric hold",
            presets = listOf(15, 30, 45, 60),
            presetLabel = ::formatSecondsShort,
            onPresetClick = actions.onSetHold,
        )

        FreeWorkoutTool.EMOM -> ProtocolSetupPanel(
            visual = visual,
            valueText = config.emomRounds.toString(),
            unitLabel = "ROUNDS",
            decrementLabel = "Remove a round",
            incrementLabel = "Add a round",
            onDecrement = { actions.onAdjustRounds(-1) },
            onIncrement = { actions.onAdjustRounds(1) },
            onStart = actions.onStart,
            modifier = modifier,
            subtitle = "${config.emomIntervalSeconds}s between rounds",
            presets = listOf(3, 5, 10, 20),
            onPresetClick = actions.onSetRounds,
        )

        FreeWorkoutTool.METRONOME -> ProtocolSetupPanel(
            visual = visual,
            valueText = config.metronomeBpm.toString(),
            unitLabel = "BPM",
            decrementLabel = "Slow down",
            incrementLabel = "Speed up",
            onDecrement = { actions.onAdjustBpm(-FreeWorkoutDefaults.MetronomeStepBpm) },
            onIncrement = { actions.onAdjustBpm(FreeWorkoutDefaults.MetronomeStepBpm) },
            onStart = actions.onStart,
            modifier = modifier,
            subtitle = "Set your tempo",
            presets = listOf(60, 90, 120, 160),
            onPresetClick = actions.onSetBpm,
        )
    }
}

// endregion

// region Running

@Composable
private fun RunningContent(
    running: FreeWorkoutRunning?,
    actions: FreeWorkoutActions,
    modifier: Modifier = Modifier,
) {
    if (running == null) return

    when (running) {
        is FreeWorkoutRunning.Rest -> RestPhase(
            restSecondsLeft = running.secondsLeft,
            restTotalSeconds = running.totalSeconds,
            onAdjust = actions.onAdjustRunningRest,
            modifier = modifier,
            adjustStepSeconds = FreeWorkoutDefaults.RestStepSeconds,
            minAdjustableSeconds = FreeWorkoutDefaults.RestMinSeconds.toLong(),
            accent = FreeWorkoutTool.REST.visual().accent,
        )

        is FreeWorkoutRunning.Hold -> HoldPhase(
            uiState = running.uiState,
            secondsLeft = running.secondsLeft,
            targetSeconds = running.targetSeconds,
            prepareSecondsLeft = running.prepareSecondsLeft,
            title = null,
            visual = FreeWorkoutTool.HOLD.visual(),
            onStart = actions.onAgain,
            modifier = modifier,
        )

        is FreeWorkoutRunning.Emom -> EmomPhase(
            uiState = running.uiState,
            currentRound = running.currentRound,
            totalRounds = running.totalRounds,
            secondsLeft = running.secondsLeft,
            prepareSecondsLeft = running.prepareSecondsLeft,
            title = null,
            visual = FreeWorkoutTool.EMOM.visual(),
            onStart = actions.onAgain,
            modifier = modifier,
            intervalSeconds = running.intervalSeconds,
        )

        is FreeWorkoutRunning.Metronome -> MetronomePhase(
            bpm = running.bpm,
            beatCount = running.beatCount,
            isRunning = running.uiState == MetronomeUiState.RUNNING,
            title = null,
            visual = FreeWorkoutTool.METRONOME.visual(),
            onStart = actions.onAgain,
            modifier = modifier,
        )
    }
}

// endregion

// region Bottom bar

@Composable
private fun FreeWorkoutBottomBar(
    stage: FreeWorkoutStage,
    toolCompleted: Boolean,
    onFinishClick: () -> Unit,
    actions: FreeWorkoutActions,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    val secondaryContainer = colors.surfaceHigh
    val secondaryContent = colors.textPrimary

    when {
        stage is FreeWorkoutStage.Finished -> BottomBar(modifier = modifier, hazeState = hazeState) {
            ActionButton(
                text = "Back to calendar",
                onClick = actions.onSaveAndExit,
                icon = Lucide.Check,
                modifier = Modifier.weight(1f),
            )
        }

        stage is FreeWorkoutStage.Running && toolCompleted -> BottomBar(modifier = modifier, hazeState = hazeState) {
            ActionButton(
                text = "Again",
                onClick = actions.onAgain,
                icon = Lucide.RotateCcw,
                containerColor = secondaryContainer,
                contentColor = secondaryContent,
                modifier = Modifier.weight(1f),
            )
            ActionButton(
                text = "Finish",
                onClick = onFinishClick,
                icon = Lucide.Check,
                modifier = Modifier.weight(1f),
            )
        }

        stage is FreeWorkoutStage.Running -> BottomBar(modifier = modifier, hazeState = hazeState) {
            ActionButton(
                text = "Stop",
                onClick = actions.onStopTool,
                icon = Lucide.Square,
                containerColor = secondaryContainer,
                contentColor = secondaryContent,
                modifier = Modifier.weight(1f),
            )
            ActionButton(
                text = "Finish",
                onClick = onFinishClick,
                icon = Lucide.Check,
                modifier = Modifier.weight(1f),
            )
        }

        // The finish action stays available before any tool starts too, so the
        // workout can be ended at any time.
        else -> BottomBar(modifier = modifier, hazeState = hazeState) {
            ActionButton(
                text = "Finish",
                onClick = onFinishClick,
                icon = Lucide.Check,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// endregion

private fun formatSecondsShort(seconds: Int): String {
    val minutes = seconds / 60
    val remainder = seconds % 60
    return when {
        minutes == 0 -> "${seconds}s"
        remainder == 0 -> "${minutes}m"
        else -> "${minutes}m ${remainder}s"
    }
}

private fun formatElapsed(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}

// region Previews

@Preview(showBackground = true, name = "Free workout - Configure")
@Composable
private fun FreeWorkoutConfigurePreview() {
    AppTheme(theme = AppTheme.Graphite) {
        FreeWorkoutContent(
            uiState = FreeWorkoutUiState(
                stage = FreeWorkoutStage.Configure(FreeWorkoutTool.REST),
            ),
            actions = FreeWorkoutActions(),
            hazeState = remember { HazeState() },
        )
    }
}

@Preview(showBackground = true, name = "Free workout - EMOM running")
@Composable
private fun FreeWorkoutEmomRunningPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        FreeWorkoutContent(
            uiState = FreeWorkoutUiState(
                stage = FreeWorkoutStage.Running(FreeWorkoutTool.EMOM),
                running = FreeWorkoutRunning.Emom(
                    uiState = EmomUiState.RUNNING,
                    currentRound = 1,
                    totalRounds = 5,
                    secondsLeft = 36,
                    prepareSecondsLeft = 0,
                    intervalSeconds = 60,
                ),
                elapsedSeconds = 754,
                isTiming = true,
                startedAtMillis = 1_767_200_000_000L,
            ),
            actions = FreeWorkoutActions(),
            hazeState = remember { HazeState() },
        )
    }
}

@Preview(showBackground = true, name = "Free workout - Finished")
@Composable
private fun FreeWorkoutFinishedPreview() {
    AppTheme(theme = AppTheme.Graphite) {
        FreeWorkoutContent(
            uiState = FreeWorkoutUiState(
                stage = FreeWorkoutStage.Finished,
                elapsedSeconds = 1_237,
                finishedAtMillis = 1_767_200_000_000L + 1_237_000L,
                startedAtMillis = 1_767_200_000_000L,
                sessionName = "Free Workout 5 Dec",
                notes = "",
            ),
            actions = FreeWorkoutActions(),
            hazeState = remember { HazeState() },
        )
    }
}

// endregion
