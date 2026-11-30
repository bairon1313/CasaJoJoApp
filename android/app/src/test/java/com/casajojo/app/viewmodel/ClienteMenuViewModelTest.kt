package com.casajojo.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.repository.MenuRepository
import com.casajojo.app.model.OpcionMenu
import com.casajojo.app.model.Plato
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ClienteMenuViewModelTest {

    private val repository = mockk<MenuRepository>()
    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ClienteMenuViewModel

    private val fechaPrueba = LocalDate.of(2026, 12, 1)

    private val proteina = Plato(
        id = 1,
        nombre = "Carne Mechada",
        precio = 4000,
        categoria = "PROTEINA"
    )

    private val fondo1 = Plato(
        id = 2,
        nombre = "Pastel de Choclo",
        precio = 4500,
        categoria = "FONDO"
    )

    private val fondo2 = Plato(
        id = 3,
        nombre = "Lasaña",
        precio = 4200,
        categoria = "FONDO"
    )

    private val acompanamiento1 = Plato(
        id = 4,
        nombre = "Arroz",
        precio = 1500,
        categoria = "ACOMPAÑAMIENTO"
    )

    private val acompanamiento2 = Plato(
        id = 5,
        nombre = "Puré",
        precio = 1500,
        categoria = "ACOMPAÑAMIENTO"
    )

    private val ensalada = Plato(
        id = 6,
        nombre = "Ensalada Chilena",
        precio = 1200,
        categoria = "ENSALADA"
    )

    private val postre = Plato(
        id = 7,
        nombre = "Leche Asada",
        precio = 1500,
        categoria = "POSTRE"
    )

    private val bebida = Plato(
        id = 8,
        nombre = "Jugo Natural",
        precio = 1500,
        categoria = "BEBIDA"
    )

    private val platosPrueba = listOf(
        proteina,
        fondo1,
        fondo2,
        acompanamiento1,
        acompanamiento2,
        ensalada,
        postre,
        bebida
    )

    private val menuPrueba = MenuDiarioResponseDto(
        idMenu = 4,
        fechaMenu = fechaPrueba.toString(),
        estado = "PUBLICADO"
    )

    private val platosSimulados =
        MutableStateFlow<List<Plato>>(platosPrueba)

    private val menuSimulado =
        MutableStateFlow<MenuDiarioResponseDto?>(menuPrueba)

    @Before
    fun configurar() {

        Dispatchers.setMain(dispatcher)

        every {
            repository.menuDelDia
        } returns platosSimulados

        every {
            repository.menuPublicado
        } returns menuSimulado

        coEvery {
            repository.cargarMenuDelDia(any())
        } returns Unit

        viewModel = ClienteMenuViewModel(repository)
    }

    @After
    fun limpiar() {

        viewModel.viewModelScope.cancel()

        Dispatchers.resetMain()
    }

    private fun crearErrorHttp(codigo: Int): HttpException {

        return HttpException(
            Response.error<Any>(
                codigo,
                "Error de prueba".toResponseBody()
            )
        )
    }

    @Test
    fun estadoInicial_esCorrecto() = runTest {

        advanceUntilIdle()

        assertEquals(0, viewModel.estado.value.precioTotal)
        assertTrue(viewModel.obtenerPlatosSeleccionados().isEmpty())
        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarMenu_consultaMenuAlIniciar() = runTest {

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.cargarMenuDelDia(any())
        }
    }

    @Test
    fun cargarMenu_recuperaProductos() = runTest {

        advanceUntilIdle()

        assertEquals(
            platosPrueba,
            viewModel.estado.value.menuDelDia
        )

        assertEquals(
            menuPrueba,
            viewModel.menuPublicado.value
        )
    }

    @Test
    fun cargarMenu_actualizaFechaSeleccionada() = runTest {

        advanceUntilIdle()

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            fechaPrueba,
            viewModel.fechaSeleccionada.value
        )

        coVerify(atLeast = 1) {
            repository.cargarMenuDelDia(fechaPrueba.toString())
        }
    }

    @Test
    fun cargarMenu_limpiaCarritoAnterior() = runTest {

        advanceUntilIdle()

        viewModel.onProteinaSelect(proteina)
        viewModel.onObservacionesChange("Sin sal")

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertTrue(viewModel.obtenerPlatosSeleccionados().isEmpty())
        assertEquals(0, viewModel.estado.value.precioTotal)
        assertEquals("", viewModel.estado.value.observacionesAlimentarias)
    }

    @Test
    fun cargarMenu_manejaMenuNoPublicado() = runTest {

        advanceUntilIdle()

        menuSimulado.value = null

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            "No hay un menú publicado para esta fecha",
            viewModel.error.value
        )
    }

    @Test
    fun cargarMenu_manejaErrorHttp() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws crearErrorHttp(503)

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            "Error del servidor: 503",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarMenu_manejaErrorDeConexion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws IOException("Sin conexion")

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            "No se pudo conectar con el servidor",
            viewModel.error.value
        )
    }

    @Test
    fun cargarMenu_manejaErrorInesperado() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws IllegalStateException("Error de prueba")

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            "Error de prueba",
            viewModel.error.value
        )
    }

    @Test
    fun cargarMenu_manejaErrorSinMensaje() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws IllegalStateException()

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertEquals(
            "Error inesperado",
            viewModel.error.value
        )
    }

    @Test
    fun cargarMenu_manejaCancelacion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws CancellationException("Cancelado")

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarMenu_evitarSolicitudesSimultaneas() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } coAnswers {
            delay(1000)
        }

        viewModel.cargarMenu(fechaPrueba)
        viewModel.cargarMenu(fechaPrueba)

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        coVerify(exactly = 2) {
            repository.cargarMenuDelDia(any())
        }

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarMenu_permiteReintentar() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } throws IOException("Sin conexion")

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        coEvery {
            repository.cargarMenuDelDia(any())
        } returns Unit

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun onProteinaSelect_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onProteinaSelect(proteina)

        assertEquals(proteina, viewModel.estado.value.proteina)
        assertEquals(4000, viewModel.estado.value.precioTotal)

        viewModel.onProteinaSelect(proteina)

        assertNull(viewModel.estado.value.proteina)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun removerProteina_eliminaSeleccion() = runTest {

        advanceUntilIdle()

        viewModel.onProteinaSelect(proteina)
        viewModel.removerProteina()

        assertNull(viewModel.estado.value.proteina)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onPlatoFondo1Select_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onPlatoFondo1Select(fondo1)

        assertEquals(fondo1, viewModel.estado.value.platoFondo1)
        assertEquals(4500, viewModel.estado.value.precioTotal)

        viewModel.onPlatoFondo1Select(fondo1)

        assertNull(viewModel.estado.value.platoFondo1)
    }

    @Test
    fun onPlatoFondo2Select_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(OpcionMenu.DOBLE_PROTEINA)

        viewModel.onPlatoFondo2Select(fondo2)

        assertEquals(fondo2, viewModel.estado.value.platoFondo2)
        assertEquals(4200, viewModel.estado.value.precioTotal)

        viewModel.onPlatoFondo2Select(fondo2)

        assertNull(viewModel.estado.value.platoFondo2)
    }

    @Test
    fun removerPlatosFondo_eliminaSelecciones() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(OpcionMenu.DOBLE_PROTEINA)

        viewModel.onPlatoFondo1Select(fondo1)
        viewModel.onPlatoFondo2Select(fondo2)

        viewModel.removerPlatoFondo1()
        viewModel.removerPlatoFondo2()

        assertNull(viewModel.estado.value.platoFondo1)
        assertNull(viewModel.estado.value.platoFondo2)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onAcompanamiento1Select_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onAcompanamiento1Select(acompanamiento1)

        assertEquals(
            acompanamiento1,
            viewModel.estado.value.acompanamiento1
        )

        assertEquals(1500, viewModel.estado.value.precioTotal)

        viewModel.onAcompanamiento1Select(acompanamiento1)

        assertNull(viewModel.estado.value.acompanamiento1)
    }

    @Test
    fun onAcompanamiento2Select_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_ACOMPANAMIENTO
        )

        viewModel.onAcompanamiento2Select(acompanamiento2)

        assertEquals(
            acompanamiento2,
            viewModel.estado.value.acompanamiento2
        )

        viewModel.onAcompanamiento2Select(acompanamiento2)

        assertNull(viewModel.estado.value.acompanamiento2)
    }

    @Test
    fun removerAcompanamientos_eliminaSelecciones() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_ACOMPANAMIENTO
        )

        viewModel.onAcompanamiento1Select(acompanamiento1)
        viewModel.onAcompanamiento2Select(acompanamiento2)

        viewModel.removerAcompanamiento1()
        viewModel.removerAcompanamiento2()

        assertNull(viewModel.estado.value.acompanamiento1)
        assertNull(viewModel.estado.value.acompanamiento2)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onEnsaladaSelect_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onEnsaladaSelect(ensalada)

        assertEquals(ensalada, viewModel.estado.value.ensalada)
        assertEquals(1200, viewModel.estado.value.precioTotal)

        viewModel.onEnsaladaSelect(ensalada)

        assertNull(viewModel.estado.value.ensalada)
        assertFalse(viewModel.estado.value.porcionDobleEnsalada)
    }

    @Test
    fun onPorcionDobleEnsaladaChange_duplicaPrecioYCantidad() = runTest {

        advanceUntilIdle()

        viewModel.onEnsaladaSelect(ensalada)
        viewModel.onPorcionDobleEnsaladaChange(true)

        assertTrue(viewModel.estado.value.porcionDobleEnsalada)
        assertEquals(2400, viewModel.estado.value.precioTotal)
        assertEquals(2, viewModel.obtenerPlatosSeleccionados().size)

        viewModel.onPorcionDobleEnsaladaChange(false)

        assertEquals(1200, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onPorcionDobleEnsaladaChange_requiereEnsalada() = runTest {

        advanceUntilIdle()

        viewModel.onPorcionDobleEnsaladaChange(true)

        assertFalse(viewModel.estado.value.porcionDobleEnsalada)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onEnsaladaSelect_limpiaPorcionDobleAlDeseleccionar() = runTest {

        advanceUntilIdle()

        viewModel.onEnsaladaSelect(ensalada)
        viewModel.onPorcionDobleEnsaladaChange(true)
        viewModel.onEnsaladaSelect(ensalada)

        assertNull(viewModel.estado.value.ensalada)
        assertFalse(viewModel.estado.value.porcionDobleEnsalada)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun removerEnsalada_eliminaAmbasPorciones() = runTest {

        advanceUntilIdle()

        viewModel.onEnsaladaSelect(ensalada)
        viewModel.onPorcionDobleEnsaladaChange(true)

        viewModel.removerEnsalada()

        assertNull(viewModel.estado.value.ensalada)
        assertFalse(viewModel.estado.value.porcionDobleEnsalada)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onPostreSelect_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onPostreSelect(postre)

        assertEquals(postre, viewModel.estado.value.postre)
        assertEquals(1500, viewModel.estado.value.precioTotal)

        viewModel.onPostreSelect(postre)

        assertNull(viewModel.estado.value.postre)
    }

    @Test
    fun removerPostre_eliminaSeleccion() = runTest {

        advanceUntilIdle()

        viewModel.onPostreSelect(postre)
        viewModel.removerPostre()

        assertNull(viewModel.estado.value.postre)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onBebidaSelect_seleccionaYDeselecciona() = runTest {

        advanceUntilIdle()

        viewModel.onBebidaSelect(bebida)

        assertEquals(bebida, viewModel.estado.value.bebida)
        assertEquals(1500, viewModel.estado.value.precioTotal)

        viewModel.onBebidaSelect(bebida)

        assertNull(viewModel.estado.value.bebida)
    }

    @Test
    fun removerBebida_eliminaSeleccion() = runTest {

        advanceUntilIdle()

        viewModel.onBebidaSelect(bebida)
        viewModel.removerBebida()

        assertNull(viewModel.estado.value.bebida)
        assertEquals(0, viewModel.estado.value.precioTotal)
    }

    @Test
    fun onObservacionesChange_actualizaTexto() = runTest {

        advanceUntilIdle()

        viewModel.onObservacionesChange("Sin sal")

        assertEquals(
            "Sin sal",
            viewModel.estado.value.observacionesAlimentarias
        )
    }

    @Test
    fun onObservacionesChange_limita500Caracteres() = runTest {

        advanceUntilIdle()

        viewModel.onObservacionesChange("A".repeat(600))

        assertEquals(
            500,
            viewModel.estado.value.observacionesAlimentarias.length
        )
    }

    @Test
    fun combinacionEstandar_calculaTotalCorrectamente() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(OpcionMenu.ESTANDAR)

        viewModel.onProteinaSelect(proteina)
        viewModel.onAcompanamiento1Select(acompanamiento1)
        viewModel.onEnsaladaSelect(ensalada)
        viewModel.onPorcionDobleEnsaladaChange(true)
        viewModel.onBebidaSelect(bebida)

        assertEquals(9400, viewModel.estado.value.precioTotal)
        assertEquals(5, viewModel.obtenerPlatosSeleccionados().size)
    }

    @Test
    fun combinacionDobleProteina_limpiaAcompanamientos() = runTest {

        advanceUntilIdle()

        viewModel.onAcompanamiento1Select(acompanamiento1)

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_PROTEINA
        )

        viewModel.onPlatoFondo1Select(fondo1)
        viewModel.onPlatoFondo2Select(fondo2)

        assertNull(viewModel.estado.value.acompanamiento1)
        assertNull(viewModel.estado.value.acompanamiento2)

        assertEquals(8700, viewModel.estado.value.precioTotal)
    }

    @Test
    fun combinacionDobleAcompanamiento_calculaTotal() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_ACOMPANAMIENTO
        )

        viewModel.onProteinaSelect(proteina)
        viewModel.onAcompanamiento1Select(acompanamiento1)
        viewModel.onAcompanamiento2Select(acompanamiento2)

        assertEquals(7000, viewModel.estado.value.precioTotal)
        assertEquals(3, viewModel.obtenerPlatosSeleccionados().size)
    }

    @Test
    fun combinacionSoloEnsalada_limpiaProductosIncompatibles() = runTest {

        advanceUntilIdle()

        viewModel.onProteinaSelect(proteina)
        viewModel.onPlatoFondo1Select(fondo1)
        viewModel.onAcompanamiento1Select(acompanamiento1)
        viewModel.onEnsaladaSelect(ensalada)

        viewModel.onTipoCombinacionChange(
            OpcionMenu.SOLO_ENSALADA
        )

        assertNull(viewModel.estado.value.proteina)
        assertNull(viewModel.estado.value.platoFondo1)
        assertNull(viewModel.estado.value.platoFondo2)
        assertNull(viewModel.estado.value.acompanamiento1)
        assertNull(viewModel.estado.value.acompanamiento2)

        assertEquals(1200, viewModel.estado.value.precioTotal)
    }

    @Test
    fun cambiarCombinacion_eliminaSegundoFondo() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_PROTEINA
        )

        viewModel.onPlatoFondo2Select(fondo2)

        viewModel.onTipoCombinacionChange(OpcionMenu.ESTANDAR)

        assertNull(viewModel.estado.value.platoFondo2)
    }

    @Test
    fun cambiarCombinacion_eliminaSegundoAcompanamiento() = runTest {

        advanceUntilIdle()

        viewModel.onTipoCombinacionChange(
            OpcionMenu.DOBLE_ACOMPANAMIENTO
        )

        viewModel.onAcompanamiento2Select(acompanamiento2)

        viewModel.onTipoCombinacionChange(OpcionMenu.ESTANDAR)

        assertNull(viewModel.estado.value.acompanamiento2)
    }

    @Test
    fun vaciarCarrito_eliminaTodasLasSelecciones() = runTest {

        advanceUntilIdle()

        viewModel.onProteinaSelect(proteina)
        viewModel.onPlatoFondo1Select(fondo1)
        viewModel.onPlatoFondo2Select(fondo2)
        viewModel.onAcompanamiento1Select(acompanamiento1)
        viewModel.onAcompanamiento2Select(acompanamiento2)
        viewModel.onEnsaladaSelect(ensalada)
        viewModel.onPorcionDobleEnsaladaChange(true)
        viewModel.onPostreSelect(postre)
        viewModel.onBebidaSelect(bebida)
        viewModel.onObservacionesChange("Sin sal")

        viewModel.vaciarCarrito()

        val estado = viewModel.estado.value

        assertNull(estado.proteina)
        assertNull(estado.platoFondo1)
        assertNull(estado.platoFondo2)
        assertNull(estado.acompanamiento1)
        assertNull(estado.acompanamiento2)
        assertNull(estado.ensalada)
        assertNull(estado.postre)
        assertNull(estado.bebida)

        assertFalse(estado.porcionDobleEnsalada)
        assertEquals("", estado.observacionesAlimentarias)
        assertEquals(0, estado.precioTotal)

        assertTrue(viewModel.obtenerPlatosSeleccionados().isEmpty())
    }

    @Test
    fun limpiarError_eliminaMensaje() = runTest {

        advanceUntilIdle()

        menuSimulado.value = null

        viewModel.cargarMenu(fechaPrueba)

        advanceUntilIdle()

        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }
}