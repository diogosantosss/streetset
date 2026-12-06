package com.example.streetset.presentation.freeworkout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.streetset.presentation.settings.VolumeViewModel
import dev.chrisbanes.haze.HazeState
import org.koin.compose.viewmodel.koinViewModel

/**
 * Standalone free workout screen.
 *
 * The state machine (configure → run → finish) lives in [FreeWorkoutViewModel];
 * this screen only wires it to the stateless [FreeWorkoutContent].
 */
@Composable
fun FreeWorkoutScreen(
    hazeState: HazeState,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    viewModel: FreeWorkoutViewModel = koinViewModel(),
    volumeViewModel: VolumeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val volume by volumeViewModel.volume.collectAsState()

    FreeWorkoutContent(
        uiState = uiState,
        actions = FreeWorkoutActions(
            onToolClick = viewModel::selectTool,
            onExit = onBack,
            onStart = viewModel::start,
            onAdjustRest = viewModel::adjustRest,
            onSetRest = viewModel::setRestSeconds,
            onAdjustHold = viewModel::adjustHold,
            onSetHold = viewModel::setHoldSeconds,
            onAdjustRounds = viewModel::adjustEmomRounds,
            onSetRounds = viewModel::setEmomRounds,
            onAdjustBpm = viewModel::adjustMetronomeBpm,
            onSetBpm = viewModel::setMetronomeBpm,
            onAdjustRunningRest = viewModel::adjustRunningRest,
            onAgain = viewModel::again,
            onStopTool = viewModel::stopTool,
            onFinish = viewModel::finish,
            onNotesChange = viewModel::onNotesChange,
            onSaveAndExit = { viewModel.saveAndExit(onFinish) },
        ),
        hazeState = hazeState,
        volume = volume,
        onVolumeChange = volumeViewModel::setVolume,
        onVolumeChangeFinished = volumeViewModel::commit,
    )
}
