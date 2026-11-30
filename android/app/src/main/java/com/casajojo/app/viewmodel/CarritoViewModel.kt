package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.ClienteResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.repository.PedidoRepository
import com.casajojo.app.model.MenuUiState
import com.casajojo.app.model.Pedido
import com.casajojo.app.model.Plato
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class CarritoViewModel(
    private val registrarPedido: suspend (Pedido) -> Pedido =
        PedidoRepository.instancia::agregarPedido,
    private val reloj: Clock =
        Clock.system(ZoneId.of("America/Santiago"))
) : ViewModel() {

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _pedidoConfirmado = MutableStateFlow<Pedido?>(null)
    val pedidoConfirmado = _pedidoConfirmado.asStateFlow()

    // Valida y registra el pedido en el backend.
    fun confirmarPedido(
        cliente: ClienteResponseDto?,
        menu: MenuDiarioResponseDto?,
        estadoMenu: MenuUiState,
        platos: List<Plato>,
        horaRetiro: String
    ) {

        if (_cargando.value || _pedidoConfirmado.value != null) return

        _error.value = null

        if (cliente == null || !cliente.activo || cliente.idCliente <= 0) {
            _error.value = "Debes identificarte nuevamente"
            return
        }

        if (menu == null || menu.estado != "PUBLICADO") {
            _error.value = "No existe un menú publicado"
            return
        }

        if (platos.isEmpty()) {
            _error.value = "El carrito está vacío"
            return
        }

        if (horaRetiro.isBlank()) {
            _error.value = "Debes seleccionar una hora de retiro"
            return
        }

        val hora = try {
            LocalTime.parse(horaRetiro)
        } catch (e: Exception) {
            _error.value = "La hora ingresada no es válida"
            return
        }

        if (hora !in LocalTime.of(9, 0)..LocalTime.of(15, 0)) {
            _error.value =
                "La hora de retiro debe estar entre las 09:00 y las 15:00"
            return
        }

        val fecha = try {
            LocalDate.parse(menu.fechaMenu)
        } catch (e: Exception) {
            _error.value = "La fecha del menú no es válida"
            return
        }

        // Impide registrar pedidos con una fecha u hora pasada.
        if (!fecha.atTime(hora).isAfter(LocalDateTime.now(reloj))) {
            _error.value =
                "La fecha y hora de retiro deben ser posteriores a la actual"
            return
        }

        // Verifica que los productos pertenezcan al menú publicado.
        if (platos.any {
                it.idMenu != menu.idMenu ||
                        (it.idMenuDetalle ?: 0) <= 0
            }) {

            _error.value = "Existen productos que no pertenecen al menú"
            return
        }

        val nuevoPedido = Pedido(
            nombreCliente = cliente.nombre,
            telefonoCliente = cliente.telefono,
            platosSeleccionados = platos,
            observaciones = estadoMenu.observacionesAlimentarias,
            horaRetiro = horaRetiro,
            idCliente = cliente.idCliente,
            idMenu = menu.idMenu,
            fechaMenu = menu.fechaMenu,
            tipoCombinacion = estadoMenu.tipoCombinacion.name,
            porcionDobleEnsalada = estadoMenu.porcionDobleEnsalada,
            precioTotal = platos.sumOf { it.precio.toLong() }
        )

        _cargando.value = true

        viewModelScope.launch {

            try {

                // Solo confirma cuando el servidor responde correctamente.
                _pedidoConfirmado.value = registrarPedido(nuevoPedido)

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = when (e.code()) {
                    400 -> "Pedido inválido o productos no disponibles"
                    404 -> "El cliente o menú no fue encontrado"
                    409 -> "Existe un conflicto con el pedido"
                    503 -> "Servicio temporalmente no disponible"
                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _error.value =
                    "No se pudo confirmar la respuesta. Consulta con caja antes de reintentar."

            } catch (e: Exception) {

                _error.value = e.message ?: "Error al registrar el pedido"

            } finally {

                _cargando.value = false
            }
        }
    }

    // Limpia el mensaje de error.
    fun limpiarError() {
        _error.value = null
    }

    // Limpia la confirmación para permitir un nuevo pedido.
    fun limpiarConfirmacion() {
        _pedidoConfirmado.value = null
        _error.value = null
    }
}