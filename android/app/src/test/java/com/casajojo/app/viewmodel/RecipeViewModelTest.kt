package com.casajojo.app.viewmodel

import com.casajojo.app.data.remote.dto.RecipeDto
import com.casajojo.app.data.repository.RecipeRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
class RecipeViewModelTest {

    private val repository = mockk<RecipeRepository>()
    private val dispatcher = StandardTestDispatcher()

    private val recetaPrueba = RecipeDto(
        id = 1,
        name = "Classic Margherita Pizza",
        cuisine = "Italian",
        difficulty = "Easy",
        prepTimeMinutes = 20,
        caloriesPerServing = 300,
        rating = 4.6
    )

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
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
    fun cargarRecetas_obtieneRecetasCorrectamente() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } returns listOf(recetaPrueba)

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(1, viewModel.recetas.value.size)
        assertEquals(recetaPrueba, viewModel.recetas.value.first())
        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarRecetas_activaEstadoDeCarga() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } coAnswers {
            delay(1000)
            listOf(recetaPrueba)
        }

        val viewModel = RecipeViewModel(repository)

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarRecetas_manejaListaVacia() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } returns emptyList()

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertTrue(viewModel.recetas.value.isEmpty())
        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarRecetas_manejaError404() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws crearErrorHttp(404)

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "No se encontraron recetas",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarRecetas_manejaError429() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws crearErrorHttp(429)

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "Demasiadas solicitudes. Intenta nuevamente",
            viewModel.error.value
        )
    }

    @Test
    fun cargarRecetas_manejaError503() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws crearErrorHttp(503)

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "Servicio de recetas no disponible",
            viewModel.error.value
        )
    }

    @Test
    fun cargarRecetas_manejaOtrosErroresHttp() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws crearErrorHttp(500)

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "Error del servidor: 500",
            viewModel.error.value
        )
    }

    @Test
    fun cargarRecetas_manejaErrorDeConexion() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws IOException("Sin conexion")

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "No se pudo conectar con la API de recetas",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarRecetas_manejaErrorInesperado() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws IllegalStateException("Error inesperado")

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        assertEquals(
            "Error inesperado al cargar las recetas",
            viewModel.error.value
        )
    }

    @Test
    fun cargarRecetas_evitarSolicitudesSimultaneas() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } coAnswers {
            delay(1000)
            listOf(recetaPrueba)
        }

        val viewModel = RecipeViewModel(repository)

        viewModel.cargarRecetas()
        viewModel.cargarRecetas()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.obtenerRecetas()
        }
    }

    @Test
    fun cargarRecetas_permiteReintentarDespuesDeError() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws IOException("Sin conexion")

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        coEvery {
            repository.obtenerRecetas()
        } returns listOf(recetaPrueba)

        viewModel.cargarRecetas()

        advanceUntilIdle()

        assertNull(viewModel.error.value)
        assertEquals(1, viewModel.recetas.value.size)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun limpiarError_eliminaMensajeDeError() = runTest {

        coEvery {
            repository.obtenerRecetas()
        } throws IOException("Sin conexion")

        val viewModel = RecipeViewModel(repository)

        advanceUntilIdle()

        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }
}