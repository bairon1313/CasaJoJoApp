package com.casajojo.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.repository.PedidoRepository
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

@OptIn(ExperimentalCoroutinesApi::class)
class CajaViewModelTest {

    private val repository = mockk<PedidoRepository>()
    private val dispatcher = StandardTestDispatcher()

    private val pedidoPrueba = Pedido(
        id = 3,
        nombreCliente = "Juan Pérez",
        telefonoCliente = "+56900000001",
        platosSeleccionados = emptyList(),
        observaciones = "Sin sal",
        horaRetiro = "12:30",
        estado = EstadoPedido.RECIBIDO,
        idCliente = 1,
        idMenu = 4,
        fechaMenu = "2026-12-01",
        precioTotal = 9400L
    )

    private val pedidosSimulados =
        MutableStateFlow<List<Pedido>>(emptyList())

    private lateinit var viewModel: CajaViewModel

    @Before
    fun configurar() {

        Dispatchers.setMain(dispatcher)

        pedidosSimulados.value = listOf(pedidoPrueba)

        every {
            repository.pedidos
        } returns pedidosSimulados

        coEvery {
            repository.cargarPedidos()
        } returns Unit

        coEvery {
            repository.actualizarEstado(any(), any())
        } coAnswers {

            val idPedido = firstArg<Int>()
            val nuevoEstado = secondArg<EstadoPedido>()

            pedidosSimulados.value =
                pedidosSimulados.value.map { pedido ->

                    if (pedido.id == idPedido) {
                        pedido.copy(estado = nuevoEstado)
                    } else {
                        pedido
                    }
                }
        }

        viewModel = CajaViewModel(repository)
    }

    @After
    fun limpiar() {

        viewModel.viewModelScope.cancel()

        Dispatchers.resetMain()
    }

    // Simula una respuesta HTTP de error.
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

        assertNull(viewModel.filtroEstado.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarPedidos_seEjecutaAlIniciar() = runTest {

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.cargarPedidos()
        }
    }

    @Test
    fun cargarPedidos_permiteActualizar() = runTest {

        advanceUntilIdle()

        viewModel.cargarPedidos()

        advanceUntilIdle()

        coVerify(exactly = 2) {
            repository.cargarPedidos()
        }
    }

    @Test
    fun cargarPedidos_activaEstadoDeCarga() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } coAnswers {
            delay(1000)
        }

        viewModel.cargarPedidos()

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarPedidos_evitarSolicitudesSimultaneas() = runTest {

        advanceUntilIdle()

        viewModel.cargarPedidos()
        viewModel.cargarPedidos()
        viewModel.cargarPedidos()

        advanceUntilIdle()

        coVerify(exactly = 2) {
            repository.cargarPedidos()
        }
    }

    @Test
    fun seleccionarFiltro_actualizaEstado() = runTest {

        advanceUntilIdle()

        viewModel.seleccionarFiltro(EstadoPedido.LISTO)

        assertEquals(
            EstadoPedido.LISTO,
            viewModel.filtroEstado.value
        )
    }

    @Test
    fun seleccionarFiltro_nullMuestraTodos() = runTest {

        advanceUntilIdle()

        viewModel.seleccionarFiltro(EstadoPedido.RECIBIDO)
        viewModel.seleccionarFiltro(null)

        assertNull(viewModel.filtroEstado.value)
    }

    @Test
    fun pedidos_muestraTodosLosPedidos() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba,
            pedidoPrueba.copy(
                id = 4,
                estado = EstadoPedido.LISTO
            )
        )

        advanceUntilIdle()

        assertEquals(2, viewModel.pedidos.value.size)
    }

    @Test
    fun pedidos_filtraPorEstado() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba,
            pedidoPrueba.copy(
                id = 4,
                estado = EstadoPedido.LISTO
            ),
            pedidoPrueba.copy(
                id = 5,
                estado = EstadoPedido.ENTREGADO
            )
        )

        viewModel.seleccionarFiltro(EstadoPedido.LISTO)

        advanceUntilIdle()

        assertEquals(1, viewModel.pedidos.value.size)
        assertEquals(4, viewModel.pedidos.value.first().id)
    }

    @Test
    fun pedidos_filtraCancelados() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba,
            pedidoPrueba.copy(
                id = 4,
                estado = EstadoPedido.CANCELADO
            )
        )

        viewModel.seleccionarFiltro(EstadoPedido.CANCELADO)

        advanceUntilIdle()

        assertEquals(1, viewModel.pedidos.value.size)

        assertEquals(
            EstadoPedido.CANCELADO,
            viewModel.pedidos.value.first().estado
        )
    }

    @Test
    fun pedidos_ordenaPorHoraDeRetiro() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(id = 1, horaRetiro = "14:00"),
            pedidoPrueba.copy(id = 2, horaRetiro = "10:00"),
            pedidoPrueba.copy(id = 3, horaRetiro = "12:00")
        )

        advanceUntilIdle()

        assertEquals(
            listOf(2, 3, 1),
            viewModel.pedidos.value.map { it.id }
        )
    }

    @Test
    fun pedidos_ordenaPorFecha() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(
                id = 1,
                fechaMenu = "2026-12-02"
            ),
            pedidoPrueba.copy(
                id = 2,
                fechaMenu = "2026-12-01"
            )
        )

        advanceUntilIdle()

        assertEquals(
            listOf(2, 1),
            viewModel.pedidos.value.map { it.id }
        )
    }

    @Test
    fun pedidos_ordenaPorIdCuandoCoincideHorario() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(id = 5),
            pedidoPrueba.copy(id = 1),
            pedidoPrueba.copy(id = 3)
        )

        advanceUntilIdle()

        assertEquals(
            listOf(1, 3, 5),
            viewModel.pedidos.value.map { it.id }
        )
    }

    @Test
    fun pedidos_priorizaComandasActivas() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.pedidos.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(
                id = 1,
                estado = EstadoPedido.ENTREGADO
            ),
            pedidoPrueba.copy(
                id = 2,
                estado = EstadoPedido.CANCELADO
            ),
            pedidoPrueba.copy(
                id = 3,
                estado = EstadoPedido.RECIBIDO
            )
        )

        advanceUntilIdle()

        assertEquals(
            3,
            viewModel.pedidos.value.first().id
        )
    }

    @Test
    fun conteosPorEstado_calculaCantidades() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.conteosPorEstado.collect {}
        }

        pedidosSimulados.value = listOf(
            pedidoPrueba,
            pedidoPrueba.copy(id = 4),
            pedidoPrueba.copy(
                id = 5,
                estado = EstadoPedido.LISTO
            ),
            pedidoPrueba.copy(
                id = 6,
                estado = EstadoPedido.CANCELADO
            )
        )

        advanceUntilIdle()

        val conteos = viewModel.conteosPorEstado.value

        assertEquals(4, conteos[null])
        assertEquals(2, conteos[EstadoPedido.RECIBIDO])
        assertEquals(1, conteos[EstadoPedido.LISTO])
        assertEquals(1, conteos[EstadoPedido.CANCELADO])
        assertEquals(0, conteos[EstadoPedido.ENTREGADO])
        assertEquals(0, conteos[EstadoPedido.EN_PREPARACION])
    }

    @Test
    fun avanzarEstado_pasaAEnPreparacion() = runTest {

        advanceUntilIdle()

        viewModel.avanzarEstado(pedidoPrueba)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.EN_PREPARACION,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun avanzarEstado_pasaAListo() = runTest {

        advanceUntilIdle()

        val pedido = pedidoPrueba.copy(
            estado = EstadoPedido.EN_PREPARACION
        )

        pedidosSimulados.value = listOf(pedido)

        viewModel.avanzarEstado(pedido)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.LISTO,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun avanzarEstado_pasaAEntregado() = runTest {

        advanceUntilIdle()

        val pedido = pedidoPrueba.copy(
            estado = EstadoPedido.LISTO
        )

        pedidosSimulados.value = listOf(pedido)

        viewModel.avanzarEstado(pedido)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.ENTREGADO,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun avanzarEstado_noModificaPedidoEntregado() = runTest {

        advanceUntilIdle()

        viewModel.avanzarEstado(
            pedidoPrueba.copy(
                estado = EstadoPedido.ENTREGADO
            )
        )

        coVerify(exactly = 0) {
            repository.actualizarEstado(any(), any())
        }
    }

    @Test
    fun avanzarEstado_noModificaPedidoCancelado() = runTest {

        advanceUntilIdle()

        viewModel.avanzarEstado(
            pedidoPrueba.copy(
                estado = EstadoPedido.CANCELADO
            )
        )

        coVerify(exactly = 0) {
            repository.actualizarEstado(any(), any())
        }
    }

    @Test
    fun retrocederEstado_rechazaOperacion() = runTest {

        advanceUntilIdle()

        viewModel.retrocederEstado(pedidoPrueba)

        assertEquals(
            "No se puede retroceder el estado del pedido #3",
            viewModel.error.value
        )
    }

    @Test
    fun marcarEnPreparacion_actualizaEstado() = runTest {

        advanceUntilIdle()

        viewModel.marcarEnPreparacion(3)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.EN_PREPARACION,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun marcarComoListo_actualizaEstado() = runTest {

        advanceUntilIdle()

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(
                estado = EstadoPedido.EN_PREPARACION
            )
        )

        viewModel.marcarComoListo(3)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.LISTO,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun marcarEntregado_actualizaEstado() = runTest {

        advanceUntilIdle()

        pedidosSimulados.value = listOf(
            pedidoPrueba.copy(
                estado = EstadoPedido.LISTO
            )
        )

        viewModel.marcarEntregado(3)

        advanceUntilIdle()

        assertEquals(
            EstadoPedido.ENTREGADO,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun cambiarEstado_rechazaPedidoInexistente() = runTest {

        advanceUntilIdle()

        viewModel.cambiarEstado(
            999,
            EstadoPedido.EN_PREPARACION
        )

        assertEquals(
            "Pedido no encontrado",
            viewModel.error.value
        )
    }

    @Test
    fun cambiarEstado_rechazaTransicionInvalida() = runTest {

        advanceUntilIdle()

        viewModel.cambiarEstado(
            3,
            EstadoPedido.ENTREGADO
        )

        assertEquals(
            "El cambio de estado no está permitido",
            viewModel.error.value
        )

        coVerify(exactly = 0) {
            repository.actualizarEstado(any(), any())
        }
    }

    @Test
    fun cambiarEstado_impideOperacionesSimultaneas() = runTest {

        advanceUntilIdle()

        viewModel.marcarEnPreparacion(3)
        viewModel.marcarEnPreparacion(3)

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.actualizarEstado(
                3,
                EstadoPedido.EN_PREPARACION
            )
        }
    }

    @Test
    fun cargarPedidos_manejaErroresHttp() = runTest {

        advanceUntilIdle()

        val errores = mapOf(
            400 to "La operación no está permitida",
            404 to "Pedido no encontrado",
            409 to "Conflicto con el estado actual del pedido",
            503 to "Servicio temporalmente no disponible",
            500 to "Error del servidor: 500"
        )

        errores.forEach { (codigo, mensaje) ->

            coEvery {
                repository.cargarPedidos()
            } throws crearErrorHttp(codigo)

            viewModel.cargarPedidos()

            advanceUntilIdle()

            assertEquals(mensaje, viewModel.error.value)
            assertFalse(viewModel.cargando.value)
        }
    }

    @Test
    fun cargarPedidos_manejaErrorDeConexion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } throws IOException("Sin conexion")

        viewModel.cargarPedidos()

        advanceUntilIdle()

        assertEquals(
            "No se pudo conectar con el servidor",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarPedidos_manejaErrorInesperado() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } throws IllegalStateException("Error de prueba")

        viewModel.cargarPedidos()

        advanceUntilIdle()

        assertEquals(
            "Error de prueba",
            viewModel.error.value
        )
    }

    @Test
    fun cargarPedidos_manejaErrorSinMensaje() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } throws IllegalStateException()

        viewModel.cargarPedidos()

        advanceUntilIdle()

        assertEquals(
            "Error inesperado",
            viewModel.error.value
        )
    }

    @Test
    fun cargarPedidos_manejaCancelacion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } throws CancellationException("Cancelado")

        viewModel.cargarPedidos()

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cambiarEstado_manejaErrorDelServidor() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.actualizarEstado(any(), any())
        } throws crearErrorHttp(409)

        viewModel.marcarEnPreparacion(3)

        advanceUntilIdle()

        assertEquals(
            "Conflicto con el estado actual del pedido",
            viewModel.error.value
        )

        assertEquals(
            EstadoPedido.RECIBIDO,
            pedidosSimulados.value.first().estado
        )
    }

    @Test
    fun limpiarError_eliminaMensaje() = runTest {

        advanceUntilIdle()

        viewModel.retrocederEstado(pedidoPrueba)
        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarPedidos_permiteReintentar() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } throws IOException("Sin conexion")

        viewModel.cargarPedidos()

        advanceUntilIdle()

        coEvery {
            repository.cargarPedidos()
        } returns Unit

        viewModel.cargarPedidos()

        advanceUntilIdle()

        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
    }
}