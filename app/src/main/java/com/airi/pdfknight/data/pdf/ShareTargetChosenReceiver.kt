package com.airi.pdfknight.data.pdf

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * In-process event bus triggered when the user picks a target app from the Android Share Sheet.
 */
object ShareCompletionBus {
    private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val events: SharedFlow<Unit> = _events.asSharedFlow()

    fun notifyShareTargetChosen() {
        _events.tryEmit(Unit)
    }
}

/**
 * Explicit, non-exported receiver invoked by Android's Share Sheet chooser IntentSender
 * strictly when the user selects a sharing destination (not when dismissing the sheet).
 */
class ShareTargetChosenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ShareCompletionBus.notifyShareTargetChosen()
    }
}
