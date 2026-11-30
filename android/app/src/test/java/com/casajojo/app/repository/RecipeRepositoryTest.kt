package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.ExternalApiService
import com.casajojo.app.data.remote.dto.RecipeDto
import com.casajojo.app.data.remote.dto.RecipeListResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class RecipeRepositoryTest {

    // Simulamos la API externa sin realizar solicitudes reales.
    private val api = mockk<ExternalApiService>()
    private val repository = RecipeRepository(api)

    private val recetaPrueba = RecipeDto(
        id = 1,
        name = "Classic Margherita Pizza",
        cuisine = "Italian",
        difficulty = "Easy",
        prepTimeMinutes = 20,
        caloriesPerServing = 300,
        rating = 4.6
    )

    @Test
    fun obtenerRecetas_retornaListaCorrectamente() = runTest {

        coEvery {
            api.getRecipes(20)
        } returns RecipeListResponseDto(listOf(recetaPrueba))

        val resultado = repository.obtenerRecetas()

        assertEquals(1, resultado.size)
        assertEquals(recetaPrueba, resultado.first())

        coVerify(exactly = 1) {
            api.getRecipes(20)
        }
    }

    @Test
    fun obtenerRecetas_respetaLimitePersonalizado() = runTest {

        coEvery {
            api.getRecipes(5)
        } returns RecipeListResponseDto(listOf(recetaPrueba))

        val resultado = repository.obtenerRecetas(5)

        assertEquals(1, resultado.size)

        coVerify(exactly = 1) {
            api.getRecipes(5)
        }
    }

    @Test
    fun obtenerRecetas_retornaListaVacia() = runTest {

        coEvery {
            api.getRecipes(20)
        } returns RecipeListResponseDto(emptyList())

        val resultado = repository.obtenerRecetas()

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun obtenerRecetas_rechazaLimiteCero() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.obtenerRecetas(0)
            }
        }

        coVerify(exactly = 0) {
            api.getRecipes(any())
        }
    }

    @Test
    fun obtenerRecetas_rechazaLimiteNegativo() {

        assertThrows(IllegalArgumentException::class.java) {
            runTest {
                repository.obtenerRecetas(-5)
            }
        }

        coVerify(exactly = 0) {
            api.getRecipes(any())
        }
    }

    @Test
    fun obtenerRecetas_propagaErrorDeConexion() {

        coEvery {
            api.getRecipes(20)
        } throws IOException("Sin conexion")

        val error = assertThrows(IOException::class.java) {
            runTest {
                repository.obtenerRecetas()
            }
        }

        assertEquals("Sin conexion", error.message)
    }
}