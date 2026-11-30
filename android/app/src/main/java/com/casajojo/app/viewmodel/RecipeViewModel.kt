package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.RecipeDto
import com.casajojo.app.data.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RecipeViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    // Lista de recetas obtenidas desde la API externa.
    private val _recetas = MutableStateFlow<List<RecipeDto>>(emptyList())
    val recetas = _recetas.asStateFlow()

    // Estado de carga.
    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    // Mensajes de error.
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        cargarRecetas()
    }

    // Consulta las recetas disponibles.
    fun cargarRecetas() {

        if (_cargando.value) return

        _cargando.value = true
        _error.value = null

        viewModelScope.launch {

            try {

                _recetas.value = repository.obtenerRecetas()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = when (e.code()) {

                    404 -> "No se encontraron recetas"

                    429 -> "Demasiadas solicitudes. Intenta nuevamente"

                    503 -> "Servicio de recetas no disponible"

                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _error.value = "No se pudo conectar con la API de recetas"

            } catch (e: Exception) {

                _error.value = "Error inesperado al cargar las recetas"

            } finally {

                _cargando.value = false
            }
        }
    }

    // Limpia el mensaje de error.
    fun limpiarError() {
        _error.value = null
    }
}