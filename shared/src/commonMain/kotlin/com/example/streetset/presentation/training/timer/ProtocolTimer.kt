package com.example.streetset.presentation.training.timer

import com.example.streetset.presentation.training.model.ActiveProtocolState
import kotlinx.coroutines.flow.StateFlow

/**
 * Timer for a timed protocol.
 *
 * The timer is deliberately agnostic of the training models: callers configure
 * it with the values they need (rounds, interval, duration, bpm) and then start,
 * cancel or reset it. This is what lets the free workout reuse the exact same
 * timers outside of a planned session.
 */
interface ProtocolTimer {
    val state: StateFlow<ActiveProtocolState>

    fun start()

    fun cancel()

    fun reset()
}
