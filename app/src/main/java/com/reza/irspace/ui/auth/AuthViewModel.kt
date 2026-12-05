package com.reza.irspace.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reza.irspace.data.repository.IrSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: IrSpaceRepository) : ViewModel() {
    data class State(
        val busy: Boolean = false,
        val authenticated: Boolean = false,
        val error: String? = null
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    fun login(email: String, password: String) {
        if (!valid(email, password)) return
        _state.value = State(busy = true)
        viewModelScope.launch {
            repo.login(email.trim(), password).fold(
                { _state.value = State(authenticated = true) },
                { _state.value = State(error = it.message ?: "ورود ناموفق بود.") }
            )
        }
    }

    fun register(email: String, password: String) {
        if (!valid(email, password)) return
        _state.value = State(busy = true)
        viewModelScope.launch {
            repo.register(email.trim(), password).fold(
                { response ->
                    val hasToken = !response.accessToken.isNullOrBlank()
                    _state.value = State(
                        authenticated = hasToken,
                        error = if (hasToken) null else "ثبت‌نام انجام شد؛ اکنون وارد حساب شوید."
                    )
                },
                { _state.value = State(error = it.message ?: "ثبت‌نام ناموفق بود.") }
            )
        }
    }

    private fun valid(email: String, password: String): Boolean {
        val error = when {
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                "ایمیل معتبر وارد کنید."
            password.length < 8 ->
                "گذرواژه باید حداقل ۸ نویسه داشته باشد."
            else -> null
        }
        _state.value = State(error = error)
        return error == null
    }

    fun reset() {
        _state.value = State()
    }
}
