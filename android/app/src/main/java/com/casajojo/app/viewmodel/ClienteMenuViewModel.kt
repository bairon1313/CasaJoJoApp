package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.repository.MenuRepository
import com.casajojo.app.model.MenuUiState
import com.casajojo.app.model.OpcionMenu
import com.casajojo.app.model.Plato
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

class ClienteMenuViewModel(
    private val repository: MenuRepository = MenuRepository.instancia
) : ViewModel() {

    private val _estado = MutableStateFlow(MenuUiState())
    val estado: StateFlow<MenuUiState> = _estado.asStateFlow()

    val platosDisponibles = repository.menuDelDia
    val menuPublicado = repository.menuPublicado

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _fechaSeleccionada = MutableStateFlow(
        LocalDate.now(ZoneId.of("America/Santiago"))
    )

    val fechaSeleccionada = _fechaSeleccionada.asStateFlow()

    init {

        viewModelScope.launch {

            repository.menuDelDia.collect { lista ->

                _estado.value = _estado.value.copy(
                    menuDelDia = lista
                )

                recalcularTotal()
            }
        }

        cargarMenu()
    }

    // Recupera el menú publicado de la jornada seleccionada.
    fun cargarMenu(fecha: LocalDate = _fechaSeleccionada.value) {

        if (_cargando.value) return

        _fechaSeleccionada.value = fecha
        _cargando.value = true
        _error.value = null

        viewModelScope.launch {

            try {

                vaciarCarrito()

                repository.cargarMenuDelDia(fecha.toString())

                if (menuPublicado.value == null) {
                    _error.value =
                        "No hay un menú publicado para esta fecha"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = "Error del servidor: ${e.code()}"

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

    // Selección de proteína.
    fun onProteinaSelect(plato: Plato) {

        val actual = _estado.value.proteina

        _estado.value = _estado.value.copy(
            proteina = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    fun removerProteina() {

        _estado.value = _estado.value.copy(
            proteina = null
        )

        recalcularTotal()
    }

    // Limpia las selecciones incompatibles con la combinación.
    fun onTipoCombinacionChange(opcion: OpcionMenu) {

        val actual = _estado.value

        _estado.value = actual.copy(

            tipoCombinacion = opcion,

            proteina = if (opcion == OpcionMenu.SOLO_ENSALADA)
                null else actual.proteina,

            platoFondo1 = if (opcion == OpcionMenu.SOLO_ENSALADA)
                null else actual.platoFondo1,

            platoFondo2 = if (opcion == OpcionMenu.DOBLE_PROTEINA)
                actual.platoFondo2 else null,

            acompanamiento1 = if (
                opcion == OpcionMenu.SOLO_ENSALADA ||
                opcion == OpcionMenu.DOBLE_PROTEINA
            ) null else actual.acompanamiento1,

            acompanamiento2 = if (
                opcion == OpcionMenu.DOBLE_ACOMPANAMIENTO
            ) actual.acompanamiento2 else null
        )

        recalcularTotal()
    }

    // Selección de platos de fondo.
    fun onPlatoFondo1Select(plato: Plato) {

        val actual = _estado.value.platoFondo1

        _estado.value = _estado.value.copy(
            platoFondo1 = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    fun onPlatoFondo2Select(plato: Plato) {

        val actual = _estado.value.platoFondo2

        _estado.value = _estado.value.copy(
            platoFondo2 = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    // Selección de acompañamientos.
    fun onAcompanamiento1Select(plato: Plato) {

        val actual = _estado.value.acompanamiento1

        _estado.value = _estado.value.copy(
            acompanamiento1 = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    fun onAcompanamiento2Select(plato: Plato) {

        val actual = _estado.value.acompanamiento2

        _estado.value = _estado.value.copy(
            acompanamiento2 = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    // Selección de ensalada.
    fun onEnsaladaSelect(plato: Plato) {

        val actual = _estado.value.ensalada

        val seleccion = if (actual?.id == plato.id) null else plato

        _estado.value = _estado.value.copy(

            ensalada = seleccion,

            porcionDobleEnsalada =
                seleccion != null &&
                        _estado.value.porcionDobleEnsalada
        )

        recalcularTotal()
    }

    // Permite solicitar dos porciones de ensalada.
    fun onPorcionDobleEnsaladaChange(esDoble: Boolean) {

        _estado.value = _estado.value.copy(
            porcionDobleEnsalada =
                esDoble && _estado.value.ensalada != null
        )

        recalcularTotal()
    }

    // Selección de postre.
    fun onPostreSelect(plato: Plato) {

        val actual = _estado.value.postre

        _estado.value = _estado.value.copy(
            postre = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    // Selección de bebida.
    fun onBebidaSelect(plato: Plato) {

        val actual = _estado.value.bebida

        _estado.value = _estado.value.copy(
            bebida = if (actual?.id == plato.id) null else plato
        )

        recalcularTotal()
    }

    // Limita las observaciones a 500 caracteres.
    fun onObservacionesChange(texto: String) {

        _estado.value = _estado.value.copy(
            observacionesAlimentarias = texto.take(500)
        )
    }

    // Eliminación de productos desde el carrito.
    fun removerPlatoFondo1() {

        _estado.value = _estado.value.copy(
            platoFondo1 = null
        )

        recalcularTotal()
    }

    fun removerPlatoFondo2() {

        _estado.value = _estado.value.copy(
            platoFondo2 = null
        )

        recalcularTotal()
    }

    fun removerAcompanamiento1() {

        _estado.value = _estado.value.copy(
            acompanamiento1 = null
        )

        recalcularTotal()
    }

    fun removerAcompanamiento2() {

        _estado.value = _estado.value.copy(
            acompanamiento2 = null
        )

        recalcularTotal()
    }

    fun removerEnsalada() {

        _estado.value = _estado.value.copy(
            ensalada = null,
            porcionDobleEnsalada = false
        )

        recalcularTotal()
    }

    fun removerPostre() {

        _estado.value = _estado.value.copy(
            postre = null
        )

        recalcularTotal()
    }

    fun removerBebida() {

        _estado.value = _estado.value.copy(
            bebida = null
        )

        recalcularTotal()
    }

    // Elimina todas las selecciones del carrito.
    fun vaciarCarrito() {

        _estado.value = _estado.value.copy(

            proteina = null,

            platoFondo1 = null,
            platoFondo2 = null,

            acompanamiento1 = null,
            acompanamiento2 = null,

            ensalada = null,
            porcionDobleEnsalada = false,

            postre = null,
            bebida = null,

            observacionesAlimentarias = "",

            precioTotal = 0
        )
    }

    // Obtiene los platos válidos de la combinación seleccionada.
    fun obtenerPlatosSeleccionados(): List<Plato> {

        val e = _estado.value

        val seleccionados = mutableListOf<Plato>()

        if (e.tipoCombinacion != OpcionMenu.SOLO_ENSALADA) {

            e.proteina?.let {
                seleccionados.add(it)
            }

            e.platoFondo1?.let {
                seleccionados.add(it)
            }

            if (e.tipoCombinacion == OpcionMenu.DOBLE_PROTEINA) {

                e.platoFondo2?.let {
                    seleccionados.add(it)
                }

            } else {

                e.acompanamiento1?.let {
                    seleccionados.add(it)
                }

                if (
                    e.tipoCombinacion ==
                    OpcionMenu.DOBLE_ACOMPANAMIENTO
                ) {

                    e.acompanamiento2?.let {
                        seleccionados.add(it)
                    }
                }
            }
        }

        e.ensalada?.let {

            seleccionados.add(it)

            if (e.porcionDobleEnsalada) {
                seleccionados.add(it)
            }
        }

        e.postre?.let {
            seleccionados.add(it)
        }

        e.bebida?.let {
            seleccionados.add(it)
        }

        return seleccionados
    }

    // Calcula el total utilizando los productos seleccionados.
    private fun recalcularTotal() {

        _estado.value = _estado.value.copy(
            precioTotal = obtenerPlatosSeleccionados()
                .sumOf { it.precio }
        )
    }
}