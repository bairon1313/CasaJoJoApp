package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.PedidoApiService
import com.casajojo.app.data.remote.dto.PedidoResponseDto
import com.casajojo.app.data.remote.dto.PedidoDetalleResponseDto
import com.casajojo.app.data.remote.dto.PedidoRequestDto
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import com.casajojo.app.model.Plato
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class PedidoRepositoryTest {

    private val api = mockk<PedidoApiService>()
    private val repository = PedidoRepository(api)

    private val platoPrueba = Plato(
        id = 1,
        nombre = "Carne Mechada",
        precio = 4000,
        categoria = "PROTEINA",
        disponible = true,
        idMenuDetalle = 10,
        idMenu = 4
    )

    private val pedidoPrueba = Pedido(
        id = 3,
        nombreCliente = "Juan Pérez",
        telefonoCliente = "+56900000001",
        platosSeleccionados = listOf(platoPrueba, platoPrueba),
        observaciones = "Sin sal",
        horaRetiro = "12:30",
        estado = EstadoPedido.RECIBIDO,
        idCliente = 1,
        idMenu = 4,
        fechaMenu = "2026-12-01",
        tipoCombinacion = "ESTANDAR",
        precioTotal = 8000L
    )

    private val detalleRespuesta = PedidoDetalleResponseDto(
        idPedidoDetalle = 1,
        idMenuDetalle = 10,
        idPlato = 1,
        nombrePlato = "Carne Mechada",
        categoriaPlato = "PROTEINA",
        precioUnitario = 4000,
        cantidad = 2,
        subtotal = 8000L
    )

    private val respuestaPrueba = PedidoResponseDto(
        idPedido = 3,
        idCliente = 1,
        nombreCliente = "Juan Pérez",
        telefonoCliente = "+56900000001",
        idMenu = 4,
        fechaMenu = "2026-12-01",
        tipoCombinacion = "ESTANDAR",
        porcionDobleEnsalada = false,
        horaRetiro = "12:30",
        observaciones = "Sin sal",
        precioTotal = 8000L,
        estado = "RECIBIDO",
        fechaCreacion = "2026-12-01T10:00:00Z",
        fechaActualizacion = "2026-12-01T10:00:00Z",
        pedidoMasivo = false,
        detalles = listOf(detalleRespuesta)
    )

    @Test
    fun estadoInicial_listaVacia() {

        assertTrue(repository.pedidos.value.isEmpty())
    }

    @Test
    fun cargarPedidos_recuperaPedidosCorrectamente() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(respuestaPrueba)

        repository.cargarPedidos()

        assertEquals(1, repository.pedidos.value.size)
        assertEquals(3, repository.pedidos.value.first().id)
        assertEquals(8000L, repository.pedidos.value.first().precioTotal)
    }

    @Test
    fun cargarPedidos_retornaListaVacia() = runTest {

        coEvery {
            api.listarPedidos()
        } returns emptyList()

        repository.cargarPedidos()

        assertTrue(repository.pedidos.value.isEmpty())
    }

    @Test
    fun cargarPedidos_convierteCantidadesCorrectamente() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(respuestaPrueba)

        repository.cargarPedidos()

        val pedido = repository.pedidos.value.first()

        assertEquals(2, pedido.platosSeleccionados.size)
        assertEquals("Carne Mechada", pedido.platosSeleccionados.first().nombre)
        assertEquals(4000, pedido.platosSeleccionados.first().precio)
        assertEquals(10, pedido.platosSeleccionados.first().idMenuDetalle)
        assertEquals(4, pedido.platosSeleccionados.first().idMenu)
    }

    @Test
    fun cargarPedidosPorJornada_consultaFechaCorrecta() = runTest {

        coEvery {
            api.listarPedidosPorJornada("2026-12-01")
        } returns listOf(respuestaPrueba)

        repository.cargarPedidosPorJornada("2026-12-01")

        assertEquals(1, repository.pedidos.value.size)

        coVerify(exactly = 1) {
            api.listarPedidosPorJornada("2026-12-01")
        }
    }

    @Test
    fun obtenerPedidosCliente_recuperaHistorial() = runTest {

        coEvery {
            api.listarPedidosPorCliente(1)
        } returns listOf(respuestaPrueba)

        val resultado = repository.obtenerPedidosCliente(1)

        assertEquals(1, resultado.size)
        assertEquals(1, resultado.first().idCliente)
        assertTrue(repository.pedidos.value.isEmpty())
    }

    @Test
    fun agregarPedido_registraCorrectamente() = runTest {

        coEvery {
            api.crearPedido(any())
        } returns respuestaPrueba

        val resultado = repository.agregarPedido(pedidoPrueba)

        assertEquals(3, resultado.id)
        assertEquals(8000L, resultado.precioTotal)
        assertEquals(EstadoPedido.RECIBIDO, resultado.estado)
        assertEquals(1, repository.pedidos.value.size)
    }

    @Test
    fun agregarPedido_agrupaProductosRepetidos() = runTest {

        val solicitud = slot<PedidoRequestDto>()

        coEvery {
            api.crearPedido(capture(solicitud))
        } returns respuestaPrueba

        repository.agregarPedido(pedidoPrueba)

        assertEquals(1, solicitud.captured.detalles.size)
        assertEquals(2, solicitud.captured.detalles.first().cantidad)
        assertEquals(10, solicitud.captured.detalles.first().idMenuDetalle)
    }

    @Test
    fun agregarPedido_enviaDatosCorrectos() = runTest {

        val solicitud = slot<PedidoRequestDto>()

        coEvery {
            api.crearPedido(capture(solicitud))
        } returns respuestaPrueba

        repository.agregarPedido(pedidoPrueba)

        assertEquals(1, solicitud.captured.idCliente)
        assertEquals(4, solicitud.captured.idMenu)
        assertEquals("2026-12-01", solicitud.captured.fechaMenu)
        assertEquals("12:30", solicitud.captured.horaRetiro)
        assertEquals("Sin sal", solicitud.captured.observaciones)
        assertEquals("ESTANDAR", solicitud.captured.tipoCombinacion)
    }

    @Test
    fun agregarPedido_noDuplicaRegistrosLocales() = runTest {

        coEvery {
            api.crearPedido(any())
        } returns respuestaPrueba

        repository.agregarPedido(pedidoPrueba)
        repository.agregarPedido(pedidoPrueba)

        assertEquals(1, repository.pedidos.value.size)
    }

    @Test
    fun agregarPedido_utilizaPrecioConfirmadoPorServidor() = runTest {

        coEvery {
            api.crearPedido(any())
        } returns respuestaPrueba.copy(precioTotal = 9000L)

        val resultado = repository.agregarPedido(pedidoPrueba)

        assertEquals(9000L, resultado.precioTotal)
    }

    @Test
    fun agregarPedido_rechazaClienteInvalido() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(idCliente = 0)
                )
            }
        }
    }

    @Test
    fun agregarPedido_rechazaMenuInvalido() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(idMenu = 0)
                )
            }
        }
    }

    @Test
    fun agregarPedido_rechazaFechaVacia() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(fechaMenu = "")
                )
            }
        }
    }

    @Test
    fun agregarPedido_rechazaPedidoVacio() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(
                        platosSeleccionados = emptyList()
                    )
                )
            }
        }
    }

    @Test
    fun agregarPedido_rechazaPlatoDeOtroMenu() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(
                        platosSeleccionados = listOf(
                            platoPrueba.copy(idMenu = 99)
                        )
                    )
                )
            }
        }
    }

    @Test
    fun agregarPedido_rechazaPlatoSinDetalle() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.agregarPedido(
                    pedidoPrueba.copy(
                        platosSeleccionados = listOf(
                            platoPrueba.copy(idMenuDetalle = null)
                        )
                    )
                )
            }
        }
    }

    @Test
    fun editarPedido_actualizaPedidoExistente() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(respuestaPrueba)

        coEvery {
            api.actualizarPedido(3, any())
        } returns respuestaPrueba.copy(
            observaciones = "Sin cebolla"
        )

        repository.cargarPedidos()

        val resultado = repository.editarPedido(
            pedidoPrueba.copy(observaciones = "Sin cebolla")
        )

        assertEquals("Sin cebolla", resultado.observaciones)
        assertEquals(1, repository.pedidos.value.size)

        assertEquals(
            "Sin cebolla",
            repository.pedidos.value.first().observaciones
        )
    }

    @Test
    fun actualizarEstado_sincronizaEstadoDelPedido() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(respuestaPrueba)

        coEvery {
            api.cambiarEstadoPedido(3, "EN_PREPARACION")
        } returns respuestaPrueba.copy(
            estado = "EN_PREPARACION"
        )

        repository.cargarPedidos()

        repository.actualizarEstado(
            3,
            EstadoPedido.EN_PREPARACION
        )

        assertEquals(
            EstadoPedido.EN_PREPARACION,
            repository.pedidos.value.first().estado
        )
    }

    @Test
    fun actualizarEstado_conservaOtrosPedidos() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(
            respuestaPrueba,
            respuestaPrueba.copy(idPedido = 5)
        )

        coEvery {
            api.cambiarEstadoPedido(3, "EN_PREPARACION")
        } returns respuestaPrueba.copy(
            estado = "EN_PREPARACION"
        )

        repository.cargarPedidos()

        repository.actualizarEstado(
            3,
            EstadoPedido.EN_PREPARACION
        )

        assertEquals(2, repository.pedidos.value.size)

        assertEquals(
            EstadoPedido.RECIBIDO,
            repository.pedidos.value.first { it.id == 5 }.estado
        )
    }

    @Test
    fun cancelarPedido_actualizaEstadoCorrectamente() = runTest {

        coEvery {
            api.listarPedidos()
        } returns listOf(respuestaPrueba)

        coEvery {
            api.cancelarPedido(3)
        } returns respuestaPrueba.copy(
            estado = "CANCELADO"
        )

        repository.cargarPedidos()
        repository.cancelarPedido(3)

        assertEquals(
            EstadoPedido.CANCELADO,
            repository.pedidos.value.first().estado
        )
    }

    @Test
    fun eliminarPedido_actualizaLista() = runTest {

        coEvery {
            api.eliminarPedido(3)
        } returns Response.success<Unit>(204, null)

        coEvery {
            api.listarPedidos()
        } returns listOf(
            respuestaPrueba.copy(estado = "CANCELADO")
        )

        repository.eliminarPedido(3)

        assertEquals(
            EstadoPedido.CANCELADO,
            repository.pedidos.value.first().estado
        )

        coVerify(exactly = 1) {
            api.listarPedidos()
        }
    }

    @Test
    fun eliminarPedido_propagaErrorHttp() {

        coEvery {
            api.eliminarPedido(3)
        } returns Response.error<Unit>(
            409,
            "Conflicto".toResponseBody()
        )

        val error = assertThrows(HttpException::class.java) {
            runTest {
                repository.eliminarPedido(3)
            }
        }

        assertEquals(409, error.code())

        coVerify(exactly = 0) {
            api.listarPedidos()
        }
    }

    @Test
    fun agregarPedido_propagaErrorDeConexion() {

        coEvery {
            api.crearPedido(any())
        } throws IOException("Sin conexion")

        val error = assertThrows(IOException::class.java) {
            runTest {
                repository.agregarPedido(pedidoPrueba)
            }
        }

        assertEquals("Sin conexion", error.message)
        assertTrue(repository.pedidos.value.isEmpty())
    }

    @Test
    fun cargarPedidos_propagaErrorDeConexion() {

        coEvery {
            api.listarPedidos()
        } throws IOException("Sin conexion")

        assertThrows(IOException::class.java) {
            runTest {
                repository.cargarPedidos()
            }
        }
    }
}