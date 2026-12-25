package com.airi.pdfknight.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.theme.AmberTint
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.CrimsonError
import com.airi.pdfknight.ui.theme.CrimsonTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmBorder
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate

internal enum class PendingConfirmation {
    LEAVE_FILE_SELECTED,
    CANCEL_COMPRESSION,
    ADJUST_TARGET_FROM_RESULT,
    COMPRESS_ANOTHER_FROM_RESULT,
}

private data class ConfirmationSpec(
    @param:StringRes val titleRes: Int,
    @param:StringRes val messageRes: Int,
    @param:StringRes val primaryLabelRes: Int,
    @param:StringRes val secondaryLabelRes: Int,
    val isWarning: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KnightConfirmationSheet(
    pending: PendingConfirmation,
    exportState: ResultExportState,
    onDismiss: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = SoftIvory,
        contentColor = DeepCharcoal,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = WarmBorder)
        },
    ) {
        ConfirmationSheetContent(
            pending = pending,
            exportState = exportState,
            onPrimaryAction = onPrimaryAction,
            onSecondaryConfirm = onSecondaryConfirm,
        )
    }
}

@Composable
internal fun ConfirmationSheetContent(
    pending: PendingConfirmation,
    exportState: ResultExportState,
    onPrimaryAction: () -> Unit,
    onSecondaryConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = resolveConfirmationSpec(pending = pending, exportState = exportState)
    val backdropColor = if (spec.isWarning) AmberTint else BlushTint
    val secondaryContainerColor = if (spec.isWarning) CrimsonTint else WarmSand
    val secondaryContentColor = if (spec.isWarning) CrimsonError else DeepCharcoal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(color = backdropColor, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.gemooww_alert),
                contentDescription = stringResource(R.string.cd_gemooww_mascot),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(spec.titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = DeepCharcoal,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(spec.messageRes),
            style = MaterialTheme.typography.bodyMedium,
            color = WarmSlate,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )

        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SheetActionButton(
                text = stringResource(spec.primaryLabelRes),
                containerColor = RoyalRose,
                contentColor = OnRoyalRose,
                shadowElevation = 2.dp,
                onClick = onPrimaryAction,
            )

            Spacer(modifier = Modifier.height(10.dp))

            SheetActionButton(
                text = stringResource(spec.secondaryLabelRes),
                containerColor = secondaryContainerColor,
                contentColor = secondaryContentColor,
                shadowElevation = 0.dp,
                onClick = onSecondaryConfirm,
            )
        }
    }
}

@Composable
private fun SheetActionButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    shadowElevation: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = PdfKnightButtonShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = shadowElevation,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun resolveConfirmationSpec(
    pending: PendingConfirmation,
    exportState: ResultExportState,
): ConfirmationSpec = when (pending) {
    PendingConfirmation.LEAVE_FILE_SELECTED -> ConfirmationSpec(
        titleRes = R.string.confirm_leave_file_title,
        messageRes = R.string.confirm_leave_file_message,
        primaryLabelRes = R.string.confirm_stay,
        secondaryLabelRes = R.string.confirm_leave_file_confirm,
        isWarning = false,
    )
    PendingConfirmation.CANCEL_COMPRESSION -> ConfirmationSpec(
        titleRes = R.string.confirm_cancel_compression_title,
        messageRes = R.string.confirm_cancel_compression_message,
        primaryLabelRes = R.string.confirm_continue_compression,
        secondaryLabelRes = R.string.confirm_cancel_compression_confirm,
        isWarning = true,
    )
    PendingConfirmation.ADJUST_TARGET_FROM_RESULT -> when (exportState) {
        ResultExportState.SHARED_ONLY -> ConfirmationSpec(
            titleRes = R.string.confirm_shared_copy_title,
            messageRes = R.string.confirm_shared_copy_message,
            primaryLabelRes = R.string.confirm_save_to_device,
            secondaryLabelRes = R.string.confirm_continue_without_saving,
            isWarning = false,
        )
        ResultExportState.UNSAVED,
        ResultExportState.SAVED -> ConfirmationSpec(
            titleRes = R.string.confirm_unsaved_adjust_title,
            messageRes = R.string.confirm_unsaved_adjust_message,
            primaryLabelRes = R.string.confirm_save_first,
            secondaryLabelRes = R.string.confirm_adjust_confirm,
            isWarning = true,
        )
    }
    PendingConfirmation.COMPRESS_ANOTHER_FROM_RESULT -> when (exportState) {
        ResultExportState.SHARED_ONLY -> ConfirmationSpec(
            titleRes = R.string.confirm_shared_copy_title,
            messageRes = R.string.confirm_shared_copy_message,
            primaryLabelRes = R.string.confirm_save_to_device,
            secondaryLabelRes = R.string.confirm_continue_without_saving,
            isWarning = false,
        )
        ResultExportState.UNSAVED,
        ResultExportState.SAVED -> ConfirmationSpec(
            titleRes = R.string.confirm_unsaved_new_title,
            messageRes = R.string.confirm_unsaved_new_message,
            primaryLabelRes = R.string.confirm_save_first,
            secondaryLabelRes = R.string.confirm_new_file_confirm,
            isWarning = true,
        )
    }
}

@Preview(name = "Confirmation Sheet Unsaved", showBackground = true)
@Composable
private fun ConfirmationSheetPreview() {
    PdfKnightTheme {
        Surface(color = SoftIvory) {
            ConfirmationSheetContent(
                pending = PendingConfirmation.ADJUST_TARGET_FROM_RESULT,
                exportState = ResultExportState.UNSAVED,
                onPrimaryAction = {},
                onSecondaryConfirm = {},
            )
        }
    }
}

@Preview(name = "Confirmation Sheet Shared Only", showBackground = true)
@Composable
private fun ConfirmationSheetSharedOnlyPreview() {
    PdfKnightTheme {
        Surface(color = SoftIvory) {
            ConfirmationSheetContent(
                pending = PendingConfirmation.COMPRESS_ANOTHER_FROM_RESULT,
                exportState = ResultExportState.SHARED_ONLY,
                onPrimaryAction = {},
                onSecondaryConfirm = {},
            )
        }
    }
}
