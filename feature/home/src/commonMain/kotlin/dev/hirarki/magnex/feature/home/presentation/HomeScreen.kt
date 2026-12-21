package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun HomeScreen(viewModel: GreetingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.loadGreeting()
    }

    Column(
        modifier =
            Modifier
                .safeContentPadding()
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (state.status) {
            GreetingUiState.Status.Loading -> CircularProgressIndicator()
            GreetingUiState.Status.Success -> Text(state.greeting.orEmpty())
            GreetingUiState.Status.Error -> Text(state.error ?: "Unknown error")
            GreetingUiState.Status.Empty -> Text("Ready")
        }
        Button(onClick = viewModel::loadGreeting, modifier = Modifier.padding(top = 16.dp)) {
            Text("Refresh")
        }
    }
}
