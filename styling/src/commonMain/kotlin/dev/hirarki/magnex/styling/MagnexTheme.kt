@file:Suppress("MagicNumber")

package dev.hirarki.magnex.styling

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MagnexExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val offlineContainer: Color,
    val onOfflineContainer: Color,
)

val LocalMagnexExtendedColors =
    staticCompositionLocalOf {
        MagnexExtendedColors(
            success = Color(0xFF285D3A),
            onSuccess = Color.White,
            successContainer = Color(0xFFD8F0DE),
            onSuccessContainer = Color(0xFF102F1B),
            warning = Color(0xFF765000),
            onWarning = Color.White,
            warningContainer = Color(0xFFFFE9B3),
            onWarningContainer = Color(0xFF3D2B00),
            offlineContainer = Color(0xFFE9E5DC),
            onOfflineContainer = Color(0xFF373830),
        )
    }

object MagnexSpacing {
    val xSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val section = 24.dp
    val extraLarge = 32.dp
    val screen = 24.dp
}

object MagnexSizes {
    val touchTarget = 48.dp
    val fieldHeight = 56.dp
    val icon = 24.dp
    val formMaxWidth = 480.dp
    val searchMaxWidth = 640.dp
    val profileMaxWidth = 560.dp
    val contentMaxWidth = 720.dp
}

private val LightColors =
    lightColorScheme(
        primary = Color(0xFFAE382B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDAD3),
        onPrimaryContainer = Color(0xFF410800),
        secondary = Color(0xFF59635A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE1E7DE),
        onSecondaryContainer = Color(0xFF171F18),
        tertiary = Color(0xFF725B37),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF4E1BE),
        onTertiaryContainer = Color(0xFF291B02),
        background = Color(0xFFF5F3EC),
        onBackground = Color(0xFF1D211D),
        surface = Color(0xFFFFFCF6),
        onSurface = Color(0xFF1D211D),
        surfaceVariant = Color(0xFFE9E6DD),
        onSurfaceVariant = Color(0xFF454A44),
        outline = Color(0xFF747870),
        outlineVariant = Color(0xFFC7C9C0),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFFFB4A7),
        onPrimary = Color(0xFF641B10),
        primaryContainer = Color(0xFF872C20),
        onPrimaryContainer = Color(0xFFFFDAD3),
        secondary = Color(0xFFC2CCBE),
        onSecondary = Color(0xFF293329),
        secondaryContainer = Color(0xFF404A40),
        onSecondaryContainer = Color(0xFFDEE8DA),
        tertiary = Color(0xFFD9C5A0),
        onTertiary = Color(0xFF403016),
        tertiaryContainer = Color(0xFF594522),
        onTertiaryContainer = Color(0xFFF4E1BE),
        background = Color(0xFF111411),
        onBackground = Color(0xFFE2E3DB),
        surface = Color(0xFF181D19),
        onSurface = Color(0xFFE2E3DB),
        surfaceVariant = Color(0xFF2D332D),
        onSurfaceVariant = Color(0xFFC2C7BE),
        outline = Color(0xFF8C9389),
        outlineVariant = Color(0xFF424941),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
    )

private val LightExtendedColors =
    MagnexExtendedColors(
        success = Color(0xFF285D3A),
        onSuccess = Color.White,
        successContainer = Color(0xFFD8F0DE),
        onSuccessContainer = Color(0xFF102F1B),
        warning = Color(0xFF765000),
        onWarning = Color.White,
        warningContainer = Color(0xFFFFE9B3),
        onWarningContainer = Color(0xFF3D2B00),
        offlineContainer = Color(0xFFE9E5DC),
        onOfflineContainer = Color(0xFF373830),
    )

private val DarkExtendedColors =
    MagnexExtendedColors(
        success = Color(0xFFA0D5AA),
        onSuccess = Color(0xFF12351E),
        successContainer = Color(0xFF214A2D),
        onSuccessContainer = Color(0xFFD8F0DE),
        warning = Color(0xFFE8C46E),
        onWarning = Color(0xFF3D2B00),
        warningContainer = Color(0xFF584000),
        onWarningContainer = Color(0xFFFFE9B3),
        offlineContainer = Color(0xFF3B3C34),
        onOfflineContainer = Color(0xFFE9E5DC),
    )

private val MagnexTypography =
    Typography(
        displaySmall =
            TextStyle(
                fontSize = 36.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp,
            ),
        headlineSmall =
            TextStyle(
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        titleLarge =
            TextStyle(
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        titleMedium =
            TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
            ),
        bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
        labelLarge =
            TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            ),
        labelMedium =
            TextStyle(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
    )

private val MagnexShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun MagnexTheme(content: @Composable () -> Unit) {
    val isDark = isSystemInDarkTheme()
    CompositionLocalProvider(
        LocalMagnexExtendedColors provides if (isDark) DarkExtendedColors else LightExtendedColors,
    ) {
        MaterialTheme(
            colorScheme = if (isDark) DarkColors else LightColors,
            typography = MagnexTypography,
            shapes = MagnexShapes,
            content = content,
        )
    }
}
