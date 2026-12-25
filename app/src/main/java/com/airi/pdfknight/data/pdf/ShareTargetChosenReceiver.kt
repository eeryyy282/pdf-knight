package com.airi.pdfknight.data.pdf

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * In-process conflated event bus triggered when the user picks a target app from the Android Share
 * Sheet, retaining the latest output filename token across transient lifecycle gaps.
 */
object ShareCompletionBus {
    private val _events = Channel<String>(capacity = Channel.CONFLATED)
    val events: Flow<String> = _events.receiveAsFlow()

    fun notifyShareTargetChosen(sharedOutputName: String) {
        _events.trySend(sharedOutputName)
    }
}

/**
 * Explicit, non-exported receiver invoked by Android's Share Sheet chooser IntentSender
 * strictly when the user selects a sharing destination (not when dismissing the sheet).
 */
class ShareTargetChosenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sharedOutputName = intent.getStringExtra(EXTRA_SHARED_OUTPUT_NAME).orEmpty()
        ShareCompletionBus.notifyShareTargetChosen(sharedOutputName)
    }

    companion object {
        const val EXTRA_SHARED_OUTPUT_NAME = "com.airi.pdfknight.extra.SHARED_OUTPUT_NAME"
    }
}
