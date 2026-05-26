package com.example.metricfood.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.metricfood.data.MetricFoodRepository
import com.example.metricfood.model.Local
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MetricFoodViewModel : ViewModel() {

    private val repository = MetricFoodRepository()

    // 1. ESTADOS DE DATOS
    private val _locales = MutableStateFlow<List<Local>>(emptyList())
    val locales: StateFlow<List<Local>> = _locales

    // 2. ESTADOS DE UI (Carga y Errores)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // =======================================================
    // FUNCIONES DE NEGOCIO
    // =======================================================

    fun cargarLocales() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Llamamos al repositorio
                val lista = repository.getLocales()
                _locales.value = lista
            } catch (e: Exception) {
                // Ahora sí capturamos el error para que la UI lo muestre
                _errorMessage.value = "Error al cargar locales: ${e.message}"
                Log.e("MetricFoodVM", "Falla en cargarLocales", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Estructura lista para cuando conectemos la Auth de Supabase
    fun registrarUsuario(email: String, clave: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // repository.registrarUsuario(email, clave)
                // Aquí enlazaremos la función de registro pronto
            } catch (e: Exception) {
                _errorMessage.value = "No se pudo registrar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Función auxiliar para limpiar el error después de mostrarlo en un Toast
    fun clearError() {
        _errorMessage.value = null
    }
}