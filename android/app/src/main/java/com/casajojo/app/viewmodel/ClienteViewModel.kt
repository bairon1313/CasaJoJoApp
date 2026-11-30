package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.ClienteResponseDto
import com.casajojo.app.data.repository.ClienteRepository
import com.casajojo.app.model.ClienteErrores
import com.casajojo.app.model.ClienteUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ClienteViewModel(
    private val repository: ClienteRepository = ClienteRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(ClienteUiState())
    val estado: StateFlow<ClienteUiState> = _estado.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Cliente identificado por el backend.
    private val _clienteIdentificado =
        MutableStateFlow<ClienteResponseDto?>(null)

    val clienteIdentificado = _clienteIdentificado.asStateFlow()

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombre = valor.take(100),
                errores = it.errores.copy(nombre = null)
            )
        }
    }

    fun onTelefonoChange(valor: String) {
        _estado.update {
            it.copy(
                telefono = valor.filter { digito ->
                    digito in '0'..'9'
                }.take(8),
                errores = it.errores.copy(telefono = null)
            )
        }
    }

    // Métodos temporales por compatibilidad con la pantalla.
    fun onEsPerfilEmpresaChange(valor: Boolean) {
        _estado.update {
            it.copy(
                esPerfilEmpresa = valor,
                errores = it.errores.copy(nombreEmpresa = null)
            )
        }
    }

    fun onNombreEmpresaChange(valor: String) {
        _estado.update {
            it.copy(
                nombreEmpresa = valor,
                errores = it.errores.copy(nombreEmpresa = null)
            )
        }
    }

    // Valida los datos antes de consultar el backend.
    fun validarFormulario(): Boolean {

        val actual = _estado.value
        val nombre = actual.nombre.trim()

        val patronNombre = Regex(
            """^[\p{L}][\p{L}\p{M} '\-]*$"""
        )

        val errorNombre = when {
            nombre.isBlank() ->
                "El nombre es obligatorio"

            nombre.length < 3 ->
                "El nombre debe tener al menos 3 caracteres"

            nombre.length > 100 ->
                "El nombre no puede superar los 100 caracteres"

            !patronNombre.matches(nombre) ->
                "El nombre contiene caracteres no permitidos"

            else -> null
        }

        val errorTelefono = when {
            actual.telefono.isBlank() ->
                "El teléfono es obligatorio"

            !actual.telefono.matches(Regex("[0-9]{8}")) ->
                "El teléfono debe contener exactamente 8 dígitos"

            else -> null
        }

        val errorEmpresa = if (actual.esPerfilEmpresa) {
            "El perfil empresa aún no está disponible"
        } else {
            null
        }

        val errores = ClienteErrores(
            nombre = errorNombre,
            telefono = errorTelefono,
            nombreEmpresa = errorEmpresa
        )

        _estado.update {
            it.copy(errores = errores)
        }

        return errorNombre == null &&
                errorTelefono == null &&
                errorEmpresa == null
    }

    // Identifica al cliente mediante el microservicio.
    fun ingresarCliente(
        onExito: (ClienteResponseDto) -> Unit
    ) {

        if (_cargando.value) return
        if (!validarFormulario()) return

        val actual = _estado.value

        _cargando.value = true
        _error.value = null
        _clienteIdentificado.value = null

        viewModelScope.launch {

            try {

                val cliente = repository.ingresarCliente(
                    nombre = actual.nombre.trim(),
                    telefono = "+569${actual.telefono}"
                )

                _clienteIdentificado.value = cliente

                onExito(cliente)

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = when (e.code()) {
                    400 -> "Datos inválidos o cliente inactivo"
                    404 -> "Cliente no encontrado"
                    409 -> "Conflicto con los datos registrados"
                    503 -> "Servicio temporalmente no disponible"
                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _error.value = "No se pudo conectar con el servidor"

            } catch (e: Exception) {

                _error.value = e.message ?: "Error inesperado"

            } finally {

                _cargando.value = false
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }
}