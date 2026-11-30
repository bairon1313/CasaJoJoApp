package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.repository.MenuRepository
import com.casajojo.app.model.Plato
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

class AdminViewModel(
    private val repository: MenuRepository = MenuRepository.instancia
) : ViewModel() {

    val listaPlatos = repository.platos

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _fechaSeleccionada = MutableStateFlow(
        LocalDate.now(ZoneId.of("America/Santiago"))
    )

    val fechaSeleccionada = _fechaSeleccionada.asStateFlow()

    private val _menuActual =
        MutableStateFlow<MenuDiarioResponseDto?>(null)

    val menuActual = _menuActual.asStateFlow()

    private val _detalles =
        MutableStateFlow<List<MenuDetalleResponseDto>>(emptyList())

    val detalles = _detalles.asStateFlow()

    private val _jornadaConsultada = MutableStateFlow(false)
    val jornadaConsultada = _jornadaConsultada.asStateFlow()

    init {
        cargarPlatos()
    }

    // ==================================================
    // CONSULTA DE DATOS
    // ==================================================

    // Carga el catálogo y la jornada seleccionada.
    fun cargarPlatos() {

        ejecutarOperacion {

            repository.cargarPlatos()

            consultarJornada()
        }
    }

    // Cambia la fecha del menú administrado.
    fun seleccionarFecha(fecha: LocalDate) {

        if (_cargando.value) return

        _fechaSeleccionada.value = fecha

        ejecutarOperacion {

            consultarJornada()
        }
    }

    // Consulta el menú y sus detalles.
    private suspend fun consultarJornada() {

        _jornadaConsultada.value = false
        _menuActual.value = null
        _detalles.value = emptyList()

        val menu = repository.buscarMenuPorFecha(
            _fechaSeleccionada.value.toString()
        )

        val detallesMenu = if (menu != null) {

            repository.listarDetallesMenu(menu.idMenu)

        } else {

            emptyList()
        }

        _menuActual.value = menu
        _detalles.value = detallesMenu
        _jornadaConsultada.value = true
    }

    // ==================================================
    // ADMINISTRACIÓN DEL CATÁLOGO
    // ==================================================

    fun agregarPlato(
        nombre: String,
        descripcion: String,
        precio: Int,
        categoria: String,
        onExito: () -> Unit = {}
    ) {

        if (!validarPlato(nombre, descripcion, precio, categoria)) {
            return
        }

        val plato = Plato(
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            precio = precio,
            categoria = categoria,
            disponible = true
        )

        ejecutarOperacion(
            "Plato registrado correctamente",
            onExito
        ) {

            repository.agregarPlato(plato)

            consultarJornada()
        }
    }

    fun editarPlato(
        plato: Plato,
        onExito: () -> Unit = {}
    ) {

        if (!validarPlato(
                plato.nombre,
                plato.descripcion,
                plato.precio,
                plato.categoria
            )
        ) {
            return
        }

        ejecutarOperacion(
            "Plato actualizado correctamente",
            onExito
        ) {

            repository.editarPlato(plato)

            consultarJornada()
        }
    }

    fun eliminarPlato(idPlato: Int) {

        ejecutarOperacion("Plato desactivado correctamente") {

            repository.eliminarPlato(idPlato)

            consultarJornada()
        }
    }

    fun toggleDisponibilidad(idPlato: Int) {

        ejecutarOperacion("Disponibilidad actualizada") {

            repository.toggleDisponibilidad(idPlato)

            consultarJornada()
        }
    }

    // Valida los datos de un plato.
    private fun validarPlato(
        nombre: String,
        descripcion: String,
        precio: Int,
        categoria: String
    ): Boolean {

        val mensajeError = when {

            nombre.trim().isBlank() ->
                "Ingresa el nombre del plato"

            nombre.trim().length > 100 ->
                "El nombre no puede superar los 100 caracteres"

            descripcion.length > 500 ->
                "La descripción no puede superar los 500 caracteres"

            precio < 0 ->
                "Ingresa un precio válido"

            categoria.isBlank() ->
                "Selecciona una categoría"

            else -> null
        }

        _error.value = mensajeError

        return mensajeError == null
    }

    // ==================================================
    // ADMINISTRACIÓN DEL MENÚ DIARIO
    // ==================================================

    // Crea un menú en estado borrador.
    fun crearMenu() {

        if (!_jornadaConsultada.value ||
            _menuActual.value != null
        ) return

        ejecutarOperacion("Menú creado en estado borrador") {

            repository.crearMenu(
                _fechaSeleccionada.value.toString()
            )

            consultarJornada()
        }
    }

    // Incorpora un plato del catálogo al menú.
    fun agregarPlatoAlMenu(
        plato: Plato,
        precio: Int,
        onExito: () -> Unit = {}
    ) {

        val menu = _menuActual.value ?: return

        if (menu.estado != "BORRADOR") {

            _error.value = "El menú debe estar en borrador"

            return
        }

        if (!plato.disponible || precio < 0) {

            _error.value = "El plato o su precio no son válidos"

            return
        }

        if (_detalles.value.any { it.idPlato == plato.id }) {

            _error.value = "El plato ya pertenece al menú"

            return
        }

        ejecutarOperacion(
            "Plato incorporado al menú",
            onExito
        ) {

            repository.agregarDetalleMenu(
                menu.idMenu,
                plato.id,
                precio
            )

            consultarJornada()
        }
    }

    // Actualiza el precio de un plato del menú.
    fun editarPrecioMenu(
        detalle: MenuDetalleResponseDto,
        precio: Int,
        onExito: () -> Unit = {}
    ) {

        if (_menuActual.value?.estado != "BORRADOR") return

        if (precio < 0) {

            _error.value = "Ingresa un precio válido"

            return
        }

        ejecutarOperacion(
            "Precio del menú actualizado",
            onExito
        ) {

            repository.editarDetalleMenu(
                detalle,
                precio
            )

            consultarJornada()
        }
    }

    // Retira un plato de un menú en borrador.
    fun eliminarDetalle(idMenuDetalle: Int) {

        if (_menuActual.value?.estado != "BORRADOR") return

        ejecutarOperacion("Plato retirado del menú") {

            repository.eliminarDetalleMenu(idMenuDetalle)

            consultarJornada()
        }
    }

    // Cambia la disponibilidad de un plato del menú.
    fun cambiarDisponibilidadDetalle(
        detalle: MenuDetalleResponseDto
    ) {

        val menu = _menuActual.value ?: return

        if (menu.estado == "CERRADO") return

        ejecutarOperacion("Disponibilidad del menú actualizada") {

            repository.cambiarDisponibilidadDetalle(
                detalle.idMenuDetalle,
                !detalle.disponible
            )

            consultarJornada()
        }
    }

    // Publica el menú para los clientes.
    fun publicarMenu() {

        val menu = _menuActual.value ?: return

        if (menu.estado != "BORRADOR") return

        val hayPlatosDisponibles = _detalles.value.any { detalle ->

            detalle.disponible &&
                    listaPlatos.value.any {
                        it.id == detalle.idPlato && it.disponible
                    }
        }

        if (!hayPlatosDisponibles) {

            _error.value = "Agrega al menos un plato disponible"

            return
        }

        ejecutarOperacion("Menú publicado correctamente") {

            repository.publicarMenu(menu.idMenu)

            consultarJornada()
        }
    }

    // Cierra un menú publicado.
    fun cerrarMenu() {

        val menu = _menuActual.value ?: return

        if (menu.estado != "PUBLICADO") return

        ejecutarOperacion("Menú cerrado correctamente") {

            repository.cerrarMenu(menu.idMenu)

            consultarJornada()
        }
    }

    // ==================================================
    // MANEJO DE ERRORES Y CORRUTINAS
    // ==================================================

    fun limpiarError() {

        _error.value = null
    }

    private fun ejecutarOperacion(
        mensajeExito: String? = null,
        onExito: () -> Unit = {},
        operacion: suspend () -> Unit
    ) {

        if (_cargando.value) return

        _cargando.value = true
        _error.value = null
        _mensaje.value = null

        viewModelScope.launch {

            try {

                operacion()

                _mensaje.value = mensajeExito

                onExito()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = when (e.code()) {

                    400 -> "Operación no permitida o datos inválidos"

                    404 -> "El recurso no fue encontrado"

                    409 -> "Existe un conflicto con los datos registrados"

                    503 -> "Servicio temporalmente no disponible"

                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _error.value =
                    "No se pudo confirmar la operación. Actualiza los datos antes de reintentar."

            } catch (e: Exception) {

                _error.value = e.message ?: "Error inesperado"

            } finally {

                _cargando.value = false
            }
        }
    }
}