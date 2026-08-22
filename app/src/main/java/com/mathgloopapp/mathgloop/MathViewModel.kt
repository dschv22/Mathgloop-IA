package com.mathgloopapp.mathgloop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

sealed class MathState {
    object Idle : MathState()
    object Loading : MathState()
    data class Success(val result: String, val steps: List<String> = emptyList()) : MathState()
    data class Error(val message: String) : MathState()
}

class MathViewModel : ViewModel() {
    private val apiService = MathApiService.create()

    var state by mutableStateOf<MathState>(MathState.Idle)
        private set

    fun solve(query: String) {
        viewModelScope.launch {
            state = MathState.Loading
            try {
                // Pasamos "solve" explícitamente para asegurar compatibilidad
                val response = apiService.solve(action = "solve", query = query)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body == null) {
                        state = MathState.Error("Respuesta vacía del servidor")
                    } else if (body.error != null) {
                        state = MathState.Error(body.error)
                    } else if (body.status == "ok") {
                        state = MathState.Success(
                            result = body.resultado ?: "Sin resultado",
                            steps = body.pasos ?: emptyList()
                        )
                    } else {
                        state = MathState.Error("Error desconocido del servidor")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    state = MathState.Error("Error ${response.code()}: ${errorBody ?: "Error desconocido"}")
                }
            } catch (e: Exception) {
                state = MathState.Error("Error de conexión: ${e.message}\nVerifica que el servidor esté corriendo en la IP correcta.")
            }
        }
    }
    
    fun reset() {
        state = MathState.Idle
    }
}
