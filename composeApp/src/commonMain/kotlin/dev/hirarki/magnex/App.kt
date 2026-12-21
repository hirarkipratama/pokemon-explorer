package dev.hirarki.magnex

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
import dev.hirarki.magnex.feature.home.presentation.AuthenticationScreen
import dev.hirarki.magnex.feature.home.presentation.AuthenticationViewModel
import dev.hirarki.magnex.feature.home.presentation.DetailScreen
import dev.hirarki.magnex.feature.home.presentation.HomeScreen
import dev.hirarki.magnex.feature.home.presentation.ProfileScreen
import dev.hirarki.magnex.feature.home.presentation.SearchScreen
import dev.hirarki.magnex.styling.MagnexTheme
import org.koin.compose.viewmodel.koinViewModel

private enum class MainTab { Home, Profile }

private sealed interface AppRoute {
    data object Main : AppRoute

    data object Search : AppRoute

    data class Detail(val name: String, val returnToSearch: Boolean) : AppRoute
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun App() {
    MagnexTheme {
        val authViewModel: AuthenticationViewModel = koinViewModel()
        val authState by authViewModel.state.collectAsState()

        when (val authentication = authState.authentication) {
            AuthenticationState.Loading -> Box(Modifier.fillMaxSize())
            AuthenticationState.Unauthenticated -> AuthenticationScreen(authViewModel)
            is AuthenticationState.Authenticated ->
                mainContent(
                    authentication.user.name,
                    authentication.user.email,
                    authState.isSubmitting,
                    authViewModel::logout,
                )
        }
    }
}

@Composable
private fun mainContent(
    name: String,
    email: String,
    isSubmitting: Boolean,
    onLogout: () -> Unit,
) {
    var tab by remember { mutableStateOf(MainTab.Home) }
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Main) }

    Scaffold(
        bottomBar = {
            if (route is AppRoute.Main) {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == MainTab.Home,
                        onClick = { tab = MainTab.Home },
                        label = { Text("Home") },
                        icon = {},
                    )
                    NavigationBarItem(
                        selected = tab == MainTab.Profile,
                        onClick = { tab = MainTab.Profile },
                        label = { Text("Profile") },
                        icon = {},
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val currentRoute = route) {
                AppRoute.Main ->
                    when (tab) {
                        MainTab.Home ->
                            HomeScreen(
                                onOpenSearch = { route = AppRoute.Search },
                                onOpenDetail = { route = AppRoute.Detail(it, returnToSearch = false) },
                            )
                        MainTab.Profile -> ProfileScreen(name, email, isSubmitting, onLogout)
                    }
                AppRoute.Search ->
                    SearchScreen(
                        onBack = { route = AppRoute.Main },
                        onOpenDetail = { route = AppRoute.Detail(it, returnToSearch = true) },
                    )
                is AppRoute.Detail ->
                    DetailScreen(
                        name = currentRoute.name,
                        onBack = { route = if (currentRoute.returnToSearch) AppRoute.Search else AppRoute.Main },
                    )
            }
        }
    }
}
