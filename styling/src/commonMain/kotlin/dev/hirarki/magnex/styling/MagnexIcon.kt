@file:Suppress("ktlint:standard:function-naming", "MagicNumber")

package dev.hirarki.magnex.styling

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

enum class MagnexIcon {
    Home,
    Profile,
    Search,
    Back,
    Clear,
    Visibility,
    VisibilityOff,
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun MagnexIcon(
    icon: MagnexIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val semanticModifier =
        if (contentDescription == null) {
            modifier
        } else {
            modifier.semantics { this.contentDescription = contentDescription }
        }
    Canvas(semanticModifier) {
        val strokeWidth = size.minDimension * 0.075f
        val inset = strokeWidth * 1.7f
        when (icon) {
            MagnexIcon.Home -> drawHome(tint, inset, strokeWidth)
            MagnexIcon.Profile -> drawProfile(tint, inset, strokeWidth)
            MagnexIcon.Search -> drawSearch(tint, inset, strokeWidth)
            MagnexIcon.Back -> drawBack(tint, inset, strokeWidth)
            MagnexIcon.Clear -> drawClear(tint, inset, strokeWidth)
            MagnexIcon.Visibility -> drawVisibility(tint, inset, strokeWidth, crossed = false)
            MagnexIcon.VisibilityOff -> drawVisibility(tint, inset, strokeWidth, crossed = true)
        }
    }
}

private fun DrawScope.drawHome(
    color: Color,
    inset: Float,
    stroke: Float,
) {
    val w = size.width
    val h = size.height
    val path =
        Path().apply {
            moveTo(inset, h * 0.46f)
            lineTo(w * 0.5f, inset)
            lineTo(w - inset, h * 0.46f)
            lineTo(w - inset, h - inset)
            lineTo(w * 0.62f, h - inset)
            lineTo(w * 0.62f, h * 0.64f)
            lineTo(w * 0.38f, h * 0.64f)
            lineTo(w * 0.38f, h - inset)
            lineTo(inset, h - inset)
            close()
        }
    drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawProfile(
    color: Color,
    inset: Float,
    stroke: Float,
) {
    drawCircle(
        color,
        radius = size.minDimension * 0.17f,
        center = Offset(size.width / 2f, size.height * 0.34f),
        style = Stroke(stroke),
    )
    val shoulders =
        Path().apply {
            moveTo(inset, size.height - inset)
            cubicTo(
                inset,
                size.height * 0.58f,
                size.width - inset,
                size.height * 0.58f,
                size.width - inset,
                size.height - inset,
            )
        }
    drawPath(shoulders, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawSearch(
    color: Color,
    inset: Float,
    stroke: Float,
) {
    drawCircle(
        color,
        radius = size.minDimension * 0.28f,
        center = Offset(size.width * 0.43f, size.height * 0.43f),
        style = Stroke(stroke),
    )
    drawLine(
        color,
        start = Offset(size.width * 0.64f, size.height * 0.64f),
        end = Offset(size.width - inset, size.height - inset),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawBack(
    color: Color,
    inset: Float,
    stroke: Float,
) {
    drawLine(
        color,
        Offset(size.width - inset, size.height / 2f),
        Offset(inset, size.height / 2f),
        stroke,
        StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(inset, size.height / 2f),
        Offset(size.width * 0.43f, size.height * 0.25f),
        stroke,
        StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(inset, size.height / 2f),
        Offset(size.width * 0.43f, size.height * 0.75f),
        stroke,
        StrokeCap.Round,
    )
}

private fun DrawScope.drawClear(
    color: Color,
    inset: Float,
    stroke: Float,
) {
    drawLine(color, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
    drawLine(color, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
}

private fun DrawScope.drawVisibility(
    color: Color,
    inset: Float,
    stroke: Float,
    crossed: Boolean,
) {
    val eye =
        Path().apply {
            moveTo(inset, size.height / 2f)
            cubicTo(
                size.width * 0.3f,
                size.height * 0.12f,
                size.width * 0.7f,
                size.height * 0.12f,
                size.width - inset,
                size.height / 2f,
            )
            cubicTo(
                size.width * 0.7f,
                size.height * 0.88f,
                size.width * 0.3f,
                size.height * 0.88f,
                inset,
                size.height / 2f,
            )
        }
    drawPath(eye, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
    drawCircle(color, size.minDimension * 0.12f, center = Offset(size.width / 2f, size.height / 2f))
    if (crossed) {
        drawLine(
            color,
            Offset(size.width * 0.18f, size.height * 0.82f),
            Offset(size.width * 0.82f, size.height * 0.18f),
            stroke,
            StrokeCap.Round,
        )
    }
}
