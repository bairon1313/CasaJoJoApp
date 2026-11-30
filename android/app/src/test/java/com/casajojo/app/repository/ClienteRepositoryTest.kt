package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.PedidoApiService
import com.casajojo.app.data.remote.dto.ClienteRequestDto
import com.casajojo.app.data.remote.dto.ClienteResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ClienteRepositoryTest {

    // Simulamos el microservicio de clientes y pedidos.
    private val api = mockk<PedidoApiService>()
    private val repository = ClienteRepository(api)

    private val clientePrueba = ClienteResponseDto(
        idCliente = 1,
        nombre = "Juan Pérez",
        telefono = "+56900000001",
        activo = true
    )

    private val solicitudPrueba = ClienteRequestDto(
        nombre = "Juan Pérez",
        telefono = "+56900000001",
        activo = true
    )

    @Test
    fun ingresarCliente_retornaClienteCorrectamente() = runTest {

        coEvery {
            api.ingresarORegistrarCliente(solicitudPrueba)
        } returns clientePrueba

        val resultado = repository.ingresarCliente(
            nombre = "Juan Pérez",
            telefono = "+56900000001"
        )

        assertEquals(clientePrueba, resultado)
        assertEquals(1, resultado.idCliente)
        assertTrue(resultado.activo)
    }

    @Test
    fun ingresarCliente_enviaSolicitudCorrectamente() = runTest {

        coEvery {
            api.ingresarORegistrarCliente(solicitudPrueba)
        } returns clientePrueba

        repository.ingresarCliente(
            nombre = "Juan Pérez",
            telefono = "+56900000001"
        )

        coVerify(exactly = 1) {
            api.ingresarORegistrarCliente(solicitudPrueba)
        }
    }

    @Test
    fun ingresarCliente_retornaDatosRegistradosEnServidor() = runTest {

        coEvery {
            api.ingresarORegistrarCliente(any())
        } returns clientePrueba

        val resultado = repository.ingresarCliente(
            nombre = "Juan",
            telefono = "+56900000001"
        )

        // Se conservan los datos entregados por el backend.
        assertEquals("Juan Pérez", resultado.nombre)
        assertEquals("+56900000001", resultado.telefono)
    }

    @Test
    fun ingresarCliente_propagaErrorDeConexion() {

        coEvery {
            api.ingresarORegistrarCliente(any())
        } throws IOException("Sin conexion")

        val error = assertThrows(IOException::class.java) {

            runTest {
                repository.ingresarCliente(
                    nombre = "Juan Pérez",
                    telefono = "+56900000001"
                )
            }
        }

        assertEquals("Sin conexion", error.message)
    }

    @Test
    fun ingresarCliente_propagaErrorHttp400() {

        val errorHttp = HttpException(
            Response.error<Any>(
                400,
                "Datos invalidos".toResponseBody()
            )
        )

        coEvery {
            api.ingresarORegistrarCliente(any())
        } throws errorHttp

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.ingresarCliente(
                    nombre = "Juan Pérez",
                    telefono = "+56900000001"
                )
            }
        }

        assertEquals(400, error.code())
    }

    @Test
    fun ingresarCliente_propagaErrorHttp503() {

        val errorHttp = HttpException(
            Response.error<Any>(
                503,
                "Servicio no disponible".toResponseBody()
            )
        )

        coEvery {
            api.ingresarORegistrarCliente(any())
        } throws errorHttp

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.ingresarCliente(
                    nombre = "Juan Pérez",
                    telefono = "+56900000001"
                )
            }
        }

        assertEquals(503, error.code())
    }
}