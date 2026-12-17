package dev.anis.core.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.IconButtonDefaults
import dev.anis.core.presentation.theme.AnisColors

/** A small − or + button beside a number set with the bezel. */
@Composable
fun StepButton(onClick: () -> Unit, description: String, plus: Boolean) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp).semantics { contentDescription = description },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = AnisColors.Ink,
            contentColor = AnisColors.Gold,
        ),
        border = BorderStroke(1.dp, AnisColors.Gold.copy(alpha = 0.45f)),
    ) {
        Canvas(Modifier.size(12.dp)) {
            val stroke = 2.dp.toPx()
            val mid = size.height / 2
            drawLine(AnisColors.Gold, Offset(0f, mid), Offset(size.width, mid), stroke)
            if (plus) drawLine(AnisColors.Gold, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke)
        }
    }
}
