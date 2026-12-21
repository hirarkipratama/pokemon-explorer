package dev.hirarki.magnex

import androidx.compose.runtime.Composable
import dev.hirarki.magnex.feature.home.presentation.HomeScreen
import dev.hirarki.magnex.styling.MagnexTheme

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun App() {
    MagnexTheme {
        dev.hirarki.magnex.feature.home.presentation.AuthenticationScreen()
    }
}
