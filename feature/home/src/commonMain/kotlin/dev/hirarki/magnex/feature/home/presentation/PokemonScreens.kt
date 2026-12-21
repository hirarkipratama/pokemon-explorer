package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun SearchScreen(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is SearchEvent.NavigateToDetail) onOpenDetail(event.name)
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text("Search Pokémon", fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Pokémon name") },
            isError = state.error != null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
        Button(onClick = viewModel::submit, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Text("Search")
        }
        when {
            state.isLoading -> LoadingState()
            state.error != null -> ErrorState(state.error!!) { viewModel.submit() }
            state.result != null ->
                Card(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text(state.result!!.name.replaceFirstChar { it.titlecase() }, fontWeight = FontWeight.Bold)
                        Button(onClick = viewModel::selectResult, modifier = Modifier.padding(top = 12.dp)) { Text("View details") }
                    }
                }
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun DetailScreen(
    name: String,
    onBack: () -> Unit,
    viewModel: DetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(name) { viewModel.load(name) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text(name.replaceFirstChar { it.titlecase() }, fontWeight = FontWeight.Bold)
        when {
            state.isLoading -> LoadingState()
            state.error != null -> ErrorState(state.error!!) { viewModel.load(name) }
            state.pokemon != null -> {
                Text("Abilities", modifier = Modifier.padding(top = 20.dp, bottom = 8.dp), fontWeight = FontWeight.Medium)
                if (state.pokemon!!.abilities.isEmpty()) {
                    Text("No abilities available")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.pokemon!!.abilities) { ability ->
                            Card(Modifier.fillMaxWidth()) {
                                Text(ability.name.replace('-', ' ').replaceFirstChar { it.titlecase() }, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun ProfileScreen(
    name: String,
    email: String,
    isSubmitting: Boolean,
    onLogout: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Profile", fontWeight = FontWeight.Bold)
        Text(name, modifier = Modifier.padding(top = 16.dp), textAlign = TextAlign.Center)
        Text(email, modifier = Modifier.padding(top = 6.dp), textAlign = TextAlign.Center)
        if (isSubmitting) {
            CircularProgressIndicator(Modifier.padding(top = 20.dp))
        } else {
            Button(onClick = onLogout, modifier = Modifier.padding(top = 20.dp)) { Text("Logout") }
        }
    }
}
