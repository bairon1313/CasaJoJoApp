package com.casajojo.app.viewmodel

import com.casajojo.app.data.remote.dto.ClienteResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.model.MenuUiState
import com.casajojo.app.model.Pedido
import com.casajojo.app.model.Plato
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    // Reloj fijo para evitar depender de la fecha real.
    private val reloj = Clock.fixed(
        Instant.parse("2026-12-01T13:00:00Z"),
        ZoneId.of("America/Santiago")
    )

    private val clientePrueba = ClienteResponseDto(
        idCliente = 1,
        nombre = "Juan Pérez",
        telefono = "+56900000001",
        activo = true
    )

    private val menuPrueba = MenuDiarioResponseDto(
        idMenu = 4,
        fechaMenu = "2026-12-02",
        estado = "PUBLICADO"
    )

    private val platoPrueba = Plato(
        id = 1,
        nombre = "Carne Mechada",
        precio = 4000,
        categoria = "PROTEINA",
        disponible = true,
        idMenuDetalle = 10,
        idMenu = 4
    )

    private val estadoMenu = MenuUiState(
        observacionesAlimentarias = "Sin sal",
        porcionDobleEnsalada = false
    )

    private lateinit var viewModel: CarritoViewModel

    private var solicitudes = 0
    private var pedidoEnviado: Pedido? = null

    @Before
    fun configurar() {

        Dispatchers.setMain(dispatcher)

        solicitudes = 0
        pedidoEnviado = null

        viewModel = CarritoViewModel(
            registrarPedido = { pedido ->

                solicitudes++
                pedidoEnviado = pedido

                pedido.copy(id = 3)
            },
            reloj = reloj
        )
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    // Permite reutilizar los datos del pedido.
    private fun confirmar(
        cliente: ClienteResponseDto? = clientePrueba,
        menu: MenuDiarioResponseDto? = menuPrueba,
        platos: List<Plato> = listOf(platoPrueba),
        hora: String = "12:30"
    ) {

        viewModel.confirmarPedido(
            cliente = cliente,
            menu = menu,
            estadoMenu = estadoMenu,
            platos = platos,
            horaRetiro = hora
        )
    }

    private fun crearErrorHttp(codigo: Int): HttpException {

        return HttpException(
            Response.error<Any>(
                codigo,
                "Error de prueba".toResponseBody()
            )
        )
    }

    // Configura una respuesta fallida del servidor.
    private fun simularError(error: Exception) {

        viewModel = CarritoViewModel(
            registrarPedido = {
                throw error
            },
            reloj = reloj
        )
    }

    @Test
    fun estadoInicial_esCorrecto() {

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.pedidoConfirmado.value)
    }

    @Test
    fun confirmarPedido_rechazaClienteNulo() {

        confirmar(cliente = null)

        assertEquals(
            "Debes identificarte nuevamente",
            viewModel.error.value
        )

        assertEquals(0, solicitudes)
    }

    @Test
    fun confirmarPedido_rechazaClienteInactivo() {

        confirmar(
            cliente = clientePrueba.copy(activo = false)
        )

        assertEquals(
            "Debes identificarte nuevamente",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaIdClienteInvalido() {

        confirmar(
            cliente = clientePrueba.copy(idCliente = 0)
        )

        assertEquals(
            "Debes identificarte nuevamente",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaMenuNulo() {

        confirmar(menu = null)

        assertEquals(
            "No existe un menú publicado",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaMenuBorrador() {

        confirmar(
            menu = menuPrueba.copy(estado = "BORRADOR")
        )

        assertEquals(
            "No existe un menú publicado",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaMenuCerrado() {

        confirmar(
            menu = menuPrueba.copy(estado = "CERRADO")
        )

        assertEquals(
            "No existe un menú publicado",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaCarritoVacio() {

        confirmar(platos = emptyList())

        assertEquals(
            "El carrito está vacío",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraVacia() {

        confirmar(hora = "")

        assertEquals(
            "Debes seleccionar una hora de retiro",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraInvalida() {

        confirmar(hora = "25:70")

        assertEquals(
            "La hora ingresada no es válida",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraAnteriorAlHorario() {

        confirmar(hora = "08:59")

        assertEquals(
            "La hora de retiro debe estar entre las 09:00 y las 15:00",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraPosteriorAlHorario() {

        confirmar(hora = "15:01")

        assertEquals(
            "La hora de retiro debe estar entre las 09:00 y las 15:00",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_aceptaHoraMinima() = runTest {

        confirmar(hora = "09:00")

        advanceUntilIdle()

        assertEquals(
            "09:00",
            viewModel.pedidoConfirmado.value?.horaRetiro
        )
    }

    @Test
    fun confirmarPedido_aceptaHoraMaxima() = runTest {

        confirmar(hora = "15:00")

        advanceUntilIdle()

        assertEquals(
            "15:00",
            viewModel.pedidoConfirmado.value?.horaRetiro
        )
    }

    @Test
    fun confirmarPedido_rechazaFechaInvalida() {

        confirmar(
            menu = menuPrueba.copy(fechaMenu = "fecha-invalida")
        )

        assertEquals(
            "La fecha del menú no es válida",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaFechaPasada() {

        confirmar(
            menu = menuPrueba.copy(fechaMenu = "2026-11-30")
        )

        assertEquals(
            "La fecha y hora de retiro deben ser posteriores a la actual",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraPasadaDelMismoDia() {

        confirmar(
            menu = menuPrueba.copy(fechaMenu = "2026-12-01"),
            hora = "09:30"
        )

        assertEquals(
            "La fecha y hora de retiro deben ser posteriores a la actual",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaHoraIgualALaActual() {

        confirmar(
            menu = menuPrueba.copy(fechaMenu = "2026-12-01"),
            hora = "10:00"
        )

        assertEquals(
            "La fecha y hora de retiro deben ser posteriores a la actual",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaPlatoDeOtroMenu() {

        confirmar(
            platos = listOf(
                platoPrueba.copy(idMenu = 99)
            )
        )

        assertEquals(
            "Existen productos que no pertenecen al menú",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaPlatoSinDetalle() {

        confirmar(
            platos = listOf(
                platoPrueba.copy(idMenuDetalle = null)
            )
        )

        assertEquals(
            "Existen productos que no pertenecen al menú",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_rechazaDetalleInvalido() {

        confirmar(
            platos = listOf(
                platoPrueba.copy(idMenuDetalle = 0)
            )
        )

        assertEquals(
            "Existen productos que no pertenecen al menú",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_registraCorrectamente() = runTest {

        confirmar()

        advanceUntilIdle()

        assertEquals(
            3,
            viewModel.pedidoConfirmado.value?.id
        )

        assertEquals(1, solicitudes)
        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun confirmarPedido_enviaDatosCorrectos() = runTest {

        confirmar()

        advanceUntilIdle()

        val pedido = requireNotNull(pedidoEnviado)

        assertEquals(1, pedido.idCliente)
        assertEquals(4, pedido.idMenu)
        assertEquals("Juan Pérez", pedido.nombreCliente)
        assertEquals("+56900000001", pedido.telefonoCliente)
        assertEquals("Sin sal", pedido.observaciones)
        assertEquals("2026-12-02", pedido.fechaMenu)
        assertEquals("12:30", pedido.horaRetiro)
        assertEquals(listOf(platoPrueba), pedido.platosSeleccionados)

        assertEquals(
            estadoMenu.tipoCombinacion.name,
            pedido.tipoCombinacion
        )

        assertFalse(pedido.porcionDobleEnsalada)
    }

    @Test
    fun confirmarPedido_calculaTotalCorrectamente() = runTest {

        val acompanamiento = platoPrueba.copy(
            id = 2,
            nombre = "Arroz",
            precio = 1500,
            idMenuDetalle = 11
        )

        confirmar(
            platos = listOf(
                platoPrueba,
                acompanamiento,
                acompanamiento
            )
        )

        advanceUntilIdle()

        assertEquals(
            7000L,
            pedidoEnviado?.precioTotal
        )
    }

    @Test
    fun confirmarPedido_utilizaPrecioDelServidor() = runTest {

        viewModel = CarritoViewModel(
            registrarPedido = { pedido ->
                pedido.copy(
                    id = 3,
                    precioTotal = 4500L
                )
            },
            reloj = reloj
        )

        confirmar()

        advanceUntilIdle()

        assertEquals(
            4500L,
            viewModel.pedidoConfirmado.value?.precioTotal
        )
    }

    @Test
    fun confirmarPedido_activaEstadoDeCarga() = runTest {

        viewModel = CarritoViewModel(
            registrarPedido = { pedido ->
                delay(1000)
                pedido.copy(id = 3)
            },
            reloj = reloj
        )

        confirmar()

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun confirmarPedido_impideSolicitudesSimultaneas() = runTest {

        confirmar()
        confirmar()
        confirmar()

        advanceUntilIdle()

        assertEquals(1, solicitudes)
    }

    @Test
    fun confirmarPedido_impideDuplicarPedidoConfirmado() = runTest {

        confirmar()

        advanceUntilIdle()

        confirmar()

        advanceUntilIdle()

        assertEquals(1, solicitudes)
    }

    @Test
    fun confirmarPedido_manejaError400() = runTest {

        simularError(crearErrorHttp(400))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Pedido inválido o productos no disponibles",
            viewModel.error.value
        )

        assertNull(viewModel.pedidoConfirmado.value)
    }

    @Test
    fun confirmarPedido_manejaError404() = runTest {

        simularError(crearErrorHttp(404))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "El cliente o menú no fue encontrado",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaError409() = runTest {

        simularError(crearErrorHttp(409))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Existe un conflicto con el pedido",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaError503() = runTest {

        simularError(crearErrorHttp(503))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Servicio temporalmente no disponible",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaOtrosErroresHttp() = runTest {

        simularError(crearErrorHttp(500))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Error del servidor: 500",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaErrorDeConexion() = runTest {

        simularError(IOException("Sin conexion"))

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "No se pudo confirmar la respuesta. Consulta con caja antes de reintentar.",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.pedidoConfirmado.value)
    }

    @Test
    fun confirmarPedido_manejaErrorInesperado() = runTest {

        simularError(
            IllegalStateException("Error de prueba")
        )

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Error de prueba",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaErrorSinMensaje() = runTest {

        simularError(IllegalStateException())

        confirmar()

        advanceUntilIdle()

        assertEquals(
            "Error al registrar el pedido",
            viewModel.error.value
        )
    }

    @Test
    fun confirmarPedido_manejaCancelacion() = runTest {

        simularError(
            CancellationException("Cancelado")
        )

        confirmar()

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.pedidoConfirmado.value)
    }

    @Test
    fun limpiarError_eliminaMensaje() {

        confirmar(cliente = null)

        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }

    @Test
    fun limpiarConfirmacion_permiteNuevoPedido() = runTest {

        confirmar()

        advanceUntilIdle()

        viewModel.limpiarConfirmacion()

        assertNull(viewModel.pedidoConfirmado.value)
        assertNull(viewModel.error.value)

        confirmar()

        advanceUntilIdle()

        assertEquals(2, solicitudes)
    }
}