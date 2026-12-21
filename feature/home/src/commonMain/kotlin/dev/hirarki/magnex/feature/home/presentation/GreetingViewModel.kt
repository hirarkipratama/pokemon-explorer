package dev.hirarki.magnex.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hirarki.magnex.feature.home.domain.GreetingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GreetingUiState(
    val status: Status = Status.Empty,
    val greeting: String? = null,
    val error: String? = null,
) {
    enum class Status { Loading, Success, Empty, Error }
}

class GreetingViewModel(private val repository: GreetingRepository) : ViewModel() {
    private val _state = MutableStateFlow(GreetingUiState())
    val state: StateFlow<GreetingUiState> = _state.asStateFlow()

    @Suppress("TooGenericExceptionCaught")
    fun loadGreeting() {
        _state.value = GreetingUiState(status = GreetingUiState.Status.Loading)
        viewModelScope.launch {
            try {
                val greeting = repository.greeting()
                _state.value =
                    GreetingUiState(
                        status = GreetingUiState.Status.Success,
                        greeting = greeting,
                    )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.value =
                    GreetingUiState(
                        status = GreetingUiState.Status.Error,
                        error = error.message ?: "Unable to load greeting",
                    )
            }
        }
    }
}
