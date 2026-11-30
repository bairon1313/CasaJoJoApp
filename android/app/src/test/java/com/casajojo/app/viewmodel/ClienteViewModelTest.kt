package com.casajojo.app.viewmodel

import com.casajojo.app.data.remote.dto.ClienteResponseDto
import com.casajojo.app.data.repository.ClienteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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

@OptIn(ExperimentalCoroutinesApi::class)
class ClienteViewModelTest {

    private val repository = mockk<ClienteRepository>()
    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ClienteViewModel

    private val clientePrueba = ClienteResponseDto(
        idCliente = 1,
        nombre = "Juan Pérez",
        telefono = "+56900000001",
        activo = true
    )

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)
        viewModel = ClienteViewModel(repository)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    // Completa el formulario con datos válidos.
    private fun completarFormulario() {
        viewModel.onNombreChange("Juan Pérez")
        viewModel.onTelefonoChange("00000001")
    }

    // Simula errores HTTP del microservicio.
    private fun crearErrorHttp(codigo: Int): HttpException {
        return HttpException(
            Response.error<Any>(
                codigo,
                "Error de prueba".toResponseBody()
            )
        )
    }

    @Test
    fun estadoInicial_esCorrecto() {

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.clienteIdentificado.value)
    }

    @Test
    fun onNombreChange_actualizaNombre() {

        viewModel.onNombreChange("Juan Pérez")

        assertEquals(
            "Juan Pérez",
            viewModel.estado.value.nombre
        )
    }

    @Test
    fun onNombreChange_limitaCantidadDeCaracteres() {

        viewModel.onNombreChange("A".repeat(120))

        assertEquals(
            100,
            viewModel.estado.value.nombre.length
        )
    }

    @Test
    fun onNombreChange_limpiaError() {

        viewModel.validarFormulario()

        viewModel.onNombreChange("Juan Pérez")

        assertNull(viewModel.estado.value.errores.nombre)
    }

    @Test
    fun onTelefonoChange_aceptaSoloNumeros() {

        viewModel.onTelefonoChange("12ab34cd56ef78")

        assertEquals(
            "12345678",
            viewModel.estado.value.telefono
        )
    }

    @Test
    fun onTelefonoChange_limitaOchoDigitos() {

        viewModel.onTelefonoChange("123456789012")

        assertEquals(
            "12345678",
            viewModel.estado.value.telefono
        )
    }

    @Test
    fun onTelefonoChange_limpiaError() {

        viewModel.validarFormulario()

        viewModel.onTelefonoChange("12345678")

        assertNull(viewModel.estado.value.errores.telefono)
    }

    @Test
    fun validarFormulario_rechazaNombreVacio() {

        viewModel.onTelefonoChange("12345678")

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El nombre es obligatorio",
            viewModel.estado.value.errores.nombre
        )
    }

    @Test
    fun validarFormulario_rechazaNombreCorto() {

        viewModel.onNombreChange("Jo")
        viewModel.onTelefonoChange("12345678")

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El nombre debe tener al menos 3 caracteres",
            viewModel.estado.value.errores.nombre
        )
    }

    @Test
    fun validarFormulario_rechazaNombreConNumeros() {

        viewModel.onNombreChange("Juan123")
        viewModel.onTelefonoChange("12345678")

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El nombre contiene caracteres no permitidos",
            viewModel.estado.value.errores.nombre
        )
    }

    @Test
    fun validarFormulario_aceptaNombreConTildes() {

        viewModel.onNombreChange("María González")
        viewModel.onTelefonoChange("12345678")

        assertTrue(viewModel.validarFormulario())
    }

    @Test
    fun validarFormulario_aceptaNombreConGuion() {

        viewModel.onNombreChange("Ana-María")
        viewModel.onTelefonoChange("12345678")

        assertTrue(viewModel.validarFormulario())
    }

    @Test
    fun validarFormulario_rechazaTelefonoVacio() {

        viewModel.onNombreChange("Juan Pérez")

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El teléfono es obligatorio",
            viewModel.estado.value.errores.telefono
        )
    }

    @Test
    fun validarFormulario_rechazaTelefonoIncompleto() {

        viewModel.onNombreChange("Juan Pérez")
        viewModel.onTelefonoChange("12345")

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El teléfono debe contener exactamente 8 dígitos",
            viewModel.estado.value.errores.telefono
        )
    }

    @Test
    fun validarFormulario_aceptaDatosCorrectos() {

        completarFormulario()

        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.estado.value.errores.nombre)
        assertNull(viewModel.estado.value.errores.telefono)
    }

    @Test
    fun validarFormulario_rechazaPerfilEmpresa() {

        completarFormulario()

        viewModel.onEsPerfilEmpresaChange(true)

        assertFalse(viewModel.validarFormulario())

        assertEquals(
            "El perfil empresa aún no está disponible",
            viewModel.estado.value.errores.nombreEmpresa
        )
    }

    @Test
    fun onEsPerfilEmpresaChange_limpiaError() {

        completarFormulario()

        viewModel.onEsPerfilEmpresaChange(true)
        viewModel.validarFormulario()

        viewModel.onEsPerfilEmpresaChange(false)

        assertFalse(viewModel.estado.value.esPerfilEmpresa)
        assertNull(viewModel.estado.value.errores.nombreEmpresa)
        assertTrue(viewModel.validarFormulario())
    }

    @Test
    fun onNombreEmpresaChange_actualizaNombre() {

        viewModel.onEsPerfilEmpresaChange(true)
        viewModel.validarFormulario()

        viewModel.onNombreEmpresaChange("Empresa de prueba")

        assertEquals(
            "Empresa de prueba",
            viewModel.estado.value.nombreEmpresa
        )

        assertNull(viewModel.estado.value.errores.nombreEmpresa)
    }

    @Test
    fun ingresarCliente_identificaCorrectamente() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(
                "Juan Pérez",
                "+56900000001"
            )
        } returns clientePrueba

        var resultado: ClienteResponseDto? = null

        viewModel.ingresarCliente {
            resultado = it
        }

        advanceUntilIdle()

        assertEquals(clientePrueba, resultado)

        assertEquals(
            clientePrueba,
            viewModel.clienteIdentificado.value
        )

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun ingresarCliente_agregaPrefijoYLimpiaNombre() = runTest {

        viewModel.onNombreChange("  Juan Pérez  ")
        viewModel.onTelefonoChange("00000001")

        coEvery {
            repository.ingresarCliente(any(), any())
        } returns clientePrueba

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.ingresarCliente(
                "Juan Pérez",
                "+56900000001"
            )
        }
    }

    @Test
    fun ingresarCliente_noConsultaConDatosInvalidos() = runTest {

        var callbackEjecutado = false

        viewModel.ingresarCliente {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        assertFalse(callbackEjecutado)
        assertFalse(viewModel.cargando.value)

        coVerify(exactly = 0) {
            repository.ingresarCliente(any(), any())
        }
    }

    @Test
    fun ingresarCliente_activaEstadoDeCarga() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } coAnswers {
            delay(1000)
            clientePrueba
        }

        viewModel.ingresarCliente {}

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun ingresarCliente_evitarSolicitudesSimultaneas() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } coAnswers {
            delay(1000)
            clientePrueba
        }

        viewModel.ingresarCliente {}
        viewModel.ingresarCliente {}
        viewModel.ingresarCliente {}

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.ingresarCliente(any(), any())
        }
    }

    @Test
    fun ingresarCliente_manejaError400() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws crearErrorHttp(400)

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Datos inválidos o cliente inactivo",
            viewModel.error.value
        )

        assertNull(viewModel.clienteIdentificado.value)
    }

    @Test
    fun ingresarCliente_manejaError404() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws crearErrorHttp(404)

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Cliente no encontrado",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaError409() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws crearErrorHttp(409)

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Conflicto con los datos registrados",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaError503() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws crearErrorHttp(503)

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Servicio temporalmente no disponible",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaOtrosErroresHttp() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws crearErrorHttp(500)

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Error del servidor: 500",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaErrorDeConexion() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws IOException("Sin conexion")

        var callbackEjecutado = false

        viewModel.ingresarCliente {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        assertEquals(
            "No se pudo conectar con el servidor",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
        assertFalse(callbackEjecutado)
        assertNull(viewModel.clienteIdentificado.value)
    }

    @Test
    fun ingresarCliente_manejaErrorInesperado() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws IllegalStateException("Error de prueba")

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Error de prueba",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaErrorSinMensaje() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws IllegalStateException()

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertEquals(
            "Error inesperado",
            viewModel.error.value
        )
    }

    @Test
    fun ingresarCliente_manejaCancelacion() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws CancellationException("Cancelado")

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.clienteIdentificado.value)
    }

    @Test
    fun ingresarCliente_permiteReintentar() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws IOException("Sin conexion")

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        coEvery {
            repository.ingresarCliente(any(), any())
        } returns clientePrueba

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        assertNull(viewModel.error.value)

        assertEquals(
            clientePrueba,
            viewModel.clienteIdentificado.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun limpiarError_eliminaMensaje() = runTest {

        completarFormulario()

        coEvery {
            repository.ingresarCliente(any(), any())
        } throws IOException("Sin conexion")

        viewModel.ingresarCliente {}

        advanceUntilIdle()

        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }
}