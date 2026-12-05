package com.reza.irspace.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reza.irspace.data.repository.IrSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: IrSpaceRepository) : ViewModel() {
    data class State(
        val email: String? = null,
        val used: Int = 0,
        val limit: Int = 40,
        val loading: Boolean = true,
        val error: String? = null
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    fun refresh() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            repo.account().fold(
                { accountEnvelope ->
                    val email = accountEnvelope.account?.email
                    repo.usage().fold(
                        { usage ->
                            _state.value = State(
                                email = email,
                                used = usage.messagesUsed ?: 0,
                                limit = usage.dailyMessageLimit ?: 40,
                                loading = false
                            )
                        },
                        { error ->
                            _state.value = State(
                                email = email,
                                loading = false,
                                error = error.message ?: "دریافت سهمیه ناموفق بود."
                            )
                        }
                    )
                },
                { error ->
                    _state.value = State(
                        loading = false,
                        error = error.message ?: "دریافت اطلاعات حساب ناموفق بود."
                    )
                }
            )
        }
    }
}
