package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.MenuApiService
import com.casajojo.app.data.remote.dto.CategoriaResponseDto
import com.casajojo.app.data.remote.dto.PlatoResponseDto
import com.casajojo.app.data.remote.dto.PlatoRequestDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioRequestDto
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
import com.casajojo.app.data.remote.dto.MenuDetalleRequestDto
import com.casajojo.app.model.Plato
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class MenuRepositoryTest {

    private val api = mockk<MenuApiService>()
    private val repository = MenuRepository(api)

    private val fecha = "2026-12-01"

    private val platoPrueba = Plato(
        id = 1,
        nombre = "Carne Mechada",
        descripcion = "Carne preparada",
        precio = 4000,
        categoria = "PROTEINA",
        disponible = true
    )

    private val platoRespuesta = PlatoResponseDto(
        idPlato = 1,
        nombrePlato = "Carne Mechada",
        descripcion = "Carne preparada",
        precioPlato = 4000,
        disponible = true,
        idCategoria = 1,
        codigoCategoria = "PROTEINA",
        nombreCategoria = "Proteínas"
    )

    private val menuPrueba = MenuDiarioResponseDto(
        idMenu = 4,
        fechaMenu = fecha,
        estado = "BORRADOR"
    )

    private val detallePrueba = MenuDetalleResponseDto(
        idMenuDetalle = 10,
        idMenu = 4,
        fechaMenu = fecha,
        idPlato = 1,
        nombrePlato = "Carne Mechada",
        descripcion = "Carne preparada",
        idCategoria = 1,
        codigoCategoria = "PROTEINA",
        nombreCategoria = "Proteínas",
        precioMenu = 3500,
        disponible = true
    )

    @Before
    fun configurar() {

        coEvery {
            api.listarPlatos()
        } returns listOf(platoRespuesta)

        coEvery {
            api.listarCategoriasActivas()
        } returns listOf(
            CategoriaResponseDto(
                idCategoria = 1,
                codigoCategoria = "PROTEINA",
                nombreCategoria = "Proteínas",
                activo = true
            ),
            CategoriaResponseDto(
                idCategoria = 2,
                codigoCategoria = "FONDO",
                nombreCategoria = "Fondos",
                activo = true
            ),
            CategoriaResponseDto(
                idCategoria = 3,
                codigoCategoria = "ACOMPAÑAMIENTO",
                nombreCategoria = "Acompañamientos",
                activo = true
            )
        )

        coEvery {
            api.crearPlato(any())
        } returns platoRespuesta

        coEvery {
            api.actualizarPlato(any(), any())
        } returns platoRespuesta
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
    fun estadoInicial_esCorrecto() {

        assertTrue(repository.platos.value.isEmpty())
        assertTrue(repository.menuDelDia.value.isEmpty())
        assertNull(repository.menuPublicado.value)
    }

    @Test
    fun cargarPlatos_recuperaCatalogo() = runTest {

        repository.cargarPlatos()

        assertEquals(1, repository.platos.value.size)
        assertEquals(platoPrueba, repository.platos.value.first())
    }

    @Test
    fun cargarPlatos_manejaListaVacia() = runTest {

        coEvery {
            api.listarPlatos()
        } returns emptyList()

        repository.cargarPlatos()

        assertTrue(repository.platos.value.isEmpty())
    }

    @Test
    fun cargarPlatos_propagaErrorDeConexion() {

        coEvery {
            api.listarPlatos()
        } throws IOException("Sin conexion")

        assertThrows(IOException::class.java) {
            runTest {
                repository.cargarPlatos()
            }
        }
    }

    @Test
    fun agregarPlato_enviaDatosCorrectos() = runTest {

        val solicitud = slot<PlatoRequestDto>()

        coEvery {
            api.crearPlato(capture(solicitud))
        } returns platoRespuesta

        repository.agregarPlato(platoPrueba)

        assertEquals(1, solicitud.captured.idCategoria)
        assertEquals("Carne Mechada", solicitud.captured.nombrePlato)
        assertEquals("Carne preparada", solicitud.captured.descripcion)
        assertEquals(4000, solicitud.captured.precioPlato)
        assertTrue(solicitud.captured.disponible)
    }

    @Test
    fun agregarPlato_actualizaCatalogo() = runTest {

        repository.agregarPlato(platoPrueba)

        assertEquals(1, repository.platos.value.size)

        coVerify(exactly = 1) {
            api.listarPlatos()
        }
    }

    @Test
    fun agregarPlato_convierteCategoriaGuiso() = runTest {

        val solicitud = slot<PlatoRequestDto>()

        coEvery {
            api.crearPlato(capture(solicitud))
        } returns platoRespuesta

        repository.agregarPlato(
            platoPrueba.copy(categoria = "GUISO")
        )

        assertEquals(2, solicitud.captured.idCategoria)
    }

    @Test
    fun agregarPlato_convierteCategoriaAcompanamiento() = runTest {

        val solicitud = slot<PlatoRequestDto>()

        coEvery {
            api.crearPlato(capture(solicitud))
        } returns platoRespuesta

        repository.agregarPlato(
            platoPrueba.copy(categoria = "ACOMPANAMIENTO")
        )

        assertEquals(3, solicitud.captured.idCategoria)
    }

    @Test
    fun agregarPlato_normalizaMinusculas() = runTest {

        val solicitud = slot<PlatoRequestDto>()

        coEvery {
            api.crearPlato(capture(solicitud))
        } returns platoRespuesta

        repository.agregarPlato(
            platoPrueba.copy(categoria = "proteina")
        )

        assertEquals(1, solicitud.captured.idCategoria)
    }

    @Test
    fun agregarPlato_rechazaCategoriaInvalida() {

        assertThrows(IllegalArgumentException::class.java) {

            runTest {

                repository.agregarPlato(
                    platoPrueba.copy(categoria = "INVALIDA")
                )
            }
        }

        coVerify(exactly = 0) {
            api.crearPlato(any())
        }
    }

    @Test
    fun editarPlato_enviaIdYDatosCorrectos() = runTest {

        val solicitud = slot<PlatoRequestDto>()

        coEvery {
            api.actualizarPlato(1, capture(solicitud))
        } returns platoRespuesta.copy(precioPlato = 4500)

        repository.editarPlato(
            platoPrueba.copy(precio = 4500)
        )

        assertEquals(4500, solicitud.captured.precioPlato)

        coVerify(exactly = 1) {
            api.actualizarPlato(1, any())
        }
    }

    @Test
    fun editarPlato_actualizaCatalogo() = runTest {

        coEvery {
            api.listarPlatos()
        } returns listOf(
            platoRespuesta.copy(precioPlato = 4500)
        )

        repository.editarPlato(
            platoPrueba.copy(precio = 4500)
        )

        assertEquals(
            4500,
            repository.platos.value.first().precio
        )
    }

    @Test
    fun eliminarPlato_actualizaCatalogo() = runTest {

        coEvery {
            api.eliminarPlato(1)
        } returns Response.success<Unit>(204, null)

        coEvery {
            api.listarPlatos()
        } returns listOf(
            platoRespuesta.copy(disponible = false)
        )

        repository.eliminarPlato(1)

        assertEquals(
            false,
            repository.platos.value.first().disponible
        )
    }

    @Test
    fun eliminarPlato_propagaErrorHttp() {

        coEvery {
            api.eliminarPlato(1)
        } returns Response.error<Unit>(
            409,
            "Conflicto".toResponseBody()
        )

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.eliminarPlato(1)
            }
        }

        assertEquals(409, error.code())

        coVerify(exactly = 0) {
            api.listarPlatos()
        }
    }

    @Test
    fun toggleDisponibilidad_desactivaPlato() = runTest {

        repository.cargarPlatos()

        coEvery {
            api.cambiarDisponibilidadPlato(1, false)
        } returns platoRespuesta.copy(disponible = false)

        coEvery {
            api.listarPlatos()
        } returns listOf(
            platoRespuesta.copy(disponible = false)
        )

        repository.toggleDisponibilidad(1)

        assertEquals(
            false,
            repository.platos.value.first().disponible
        )

        coVerify(exactly = 1) {
            api.cambiarDisponibilidadPlato(1, false)
        }
    }

    @Test
    fun toggleDisponibilidad_activaPlato() = runTest {

        coEvery {
            api.listarPlatos()
        } returns listOf(
            platoRespuesta.copy(disponible = false)
        )

        repository.cargarPlatos()

        coEvery {
            api.cambiarDisponibilidadPlato(1, true)
        } returns platoRespuesta

        coEvery {
            api.listarPlatos()
        } returns listOf(platoRespuesta)

        repository.toggleDisponibilidad(1)

        assertTrue(
            repository.platos.value.first().disponible
        )
    }

    @Test
    fun toggleDisponibilidad_rechazaPlatoInexistente() {

        val error = assertThrows(
            IllegalArgumentException::class.java
        ) {

            runTest {
                repository.toggleDisponibilidad(999)
            }
        }

        assertEquals("Plato no encontrado", error.message)
    }

    @Test
    fun cargarMenuDelDia_recuperaMenuPublicado() = runTest {

        val publicado = menuPrueba.copy(
            estado = "PUBLICADO"
        )

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } returns publicado

        coEvery {
            api.listarDetallesDisponibles(4)
        } returns listOf(detallePrueba)

        repository.cargarMenuDelDia(fecha)

        assertEquals(publicado, repository.menuPublicado.value)
        assertEquals(1, repository.menuDelDia.value.size)
    }

    @Test
    fun cargarMenuDelDia_utilizaPrecioDelMenu() = runTest {

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } returns menuPrueba.copy(estado = "PUBLICADO")

        coEvery {
            api.listarDetallesDisponibles(4)
        } returns listOf(detallePrueba)

        repository.cargarMenuDelDia(fecha)

        val plato = repository.menuDelDia.value.first()

        assertEquals(3500, plato.precio)
        assertEquals(10, plato.idMenuDetalle)
        assertEquals(4, plato.idMenu)
        assertEquals("Carne Mechada", plato.nombre)
    }

    @Test
    fun cargarMenuDelDia_manejaMenuSinPlatos() = runTest {

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } returns menuPrueba.copy(estado = "PUBLICADO")

        coEvery {
            api.listarDetallesDisponibles(4)
        } returns emptyList()

        repository.cargarMenuDelDia(fecha)

        assertTrue(repository.menuDelDia.value.isEmpty())
        assertEquals(4, repository.menuPublicado.value?.idMenu)
    }

    @Test
    fun cargarMenuDelDia_manejaError404() = runTest {

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } throws crearErrorHttp(404)

        repository.cargarMenuDelDia(fecha)

        assertNull(repository.menuPublicado.value)
        assertTrue(repository.menuDelDia.value.isEmpty())

        coVerify(exactly = 0) {
            api.listarDetallesDisponibles(any())
        }
    }

    @Test
    fun cargarMenuDelDia_propagaOtrosErrores() {

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } throws crearErrorHttp(503)

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.cargarMenuDelDia(fecha)
            }
        }

        assertEquals(503, error.code())
    }

    @Test
    fun cargarMenuDelDia_limpiaMenuAnterior() = runTest {

        coEvery {
            api.obtenerMenuPublicado(fecha)
        } returns menuPrueba.copy(estado = "PUBLICADO")

        coEvery {
            api.listarDetallesDisponibles(4)
        } returns listOf(detallePrueba)

        repository.cargarMenuDelDia(fecha)

        coEvery {
            api.obtenerMenuPublicado("2026-12-02")
        } throws crearErrorHttp(404)

        repository.cargarMenuDelDia("2026-12-02")

        assertNull(repository.menuPublicado.value)
        assertTrue(repository.menuDelDia.value.isEmpty())
    }

    @Test
    fun buscarMenuPorFecha_retornaMenu() = runTest {

        coEvery {
            api.buscarMenuPorFecha(fecha)
        } returns menuPrueba

        assertEquals(
            menuPrueba,
            repository.buscarMenuPorFecha(fecha)
        )
    }

    @Test
    fun buscarMenuPorFecha_retornaNullSiNoExiste() = runTest {

        coEvery {
            api.buscarMenuPorFecha(fecha)
        } throws crearErrorHttp(404)

        assertNull(
            repository.buscarMenuPorFecha(fecha)
        )
    }

    @Test
    fun buscarMenuPorFecha_propagaErrorHttp() {

        coEvery {
            api.buscarMenuPorFecha(fecha)
        } throws crearErrorHttp(500)

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.buscarMenuPorFecha(fecha)
            }
        }

        assertEquals(500, error.code())
    }

    @Test
    fun crearMenu_enviaFechaCorrecta() = runTest {

        val solicitud = MenuDiarioRequestDto(
            fechaMenu = fecha
        )

        coEvery {
            api.crearMenu(solicitud)
        } returns menuPrueba

        val resultado = repository.crearMenu(fecha)

        assertEquals(menuPrueba, resultado)

        coVerify(exactly = 1) {
            api.crearMenu(solicitud)
        }
    }

    @Test
    fun listarDetallesMenu_recuperaDetalles() = runTest {

        coEvery {
            api.listarDetallesMenu(4)
        } returns listOf(detallePrueba)

        val resultado = repository.listarDetallesMenu(4)

        assertEquals(1, resultado.size)
        assertEquals(detallePrueba, resultado.first())
    }

    @Test
    fun agregarDetalleMenu_enviaDatosCorrectos() = runTest {

        val solicitud = MenuDetalleRequestDto(
            idMenu = 4,
            idPlato = 1,
            precioMenu = 3500,
            disponible = true
        )

        coEvery {
            api.agregarDetalleMenu(solicitud)
        } returns detallePrueba

        repository.agregarDetalleMenu(
            idMenu = 4,
            idPlato = 1,
            precio = 3500
        )

        coVerify(exactly = 1) {
            api.agregarDetalleMenu(solicitud)
        }
    }

    @Test
    fun editarDetalleMenu_actualizaPrecio() = runTest {

        val solicitud = MenuDetalleRequestDto(
            idMenu = 4,
            idPlato = 1,
            precioMenu = 4500,
            disponible = true
        )

        coEvery {
            api.actualizarDetalleMenu(10, solicitud)
        } returns detallePrueba.copy(precioMenu = 4500)

        repository.editarDetalleMenu(
            detallePrueba,
            4500
        )

        coVerify(exactly = 1) {
            api.actualizarDetalleMenu(10, solicitud)
        }
    }

    @Test
    fun editarDetalleMenu_conservaDisponibilidad() = runTest {

        val solicitud = slot<MenuDetalleRequestDto>()

        coEvery {
            api.actualizarDetalleMenu(10, capture(solicitud))
        } returns detallePrueba

        repository.editarDetalleMenu(
            detallePrueba.copy(disponible = false),
            4500
        )

        assertEquals(
            false,
            solicitud.captured.disponible
        )
    }

    @Test
    fun cambiarDisponibilidadDetalle_enviaEstadoCorrecto() = runTest {

        coEvery {
            api.cambiarDisponibilidadDetalle(10, false)
        } returns detallePrueba.copy(disponible = false)

        repository.cambiarDisponibilidadDetalle(
            10,
            false
        )

        coVerify(exactly = 1) {
            api.cambiarDisponibilidadDetalle(10, false)
        }
    }

    @Test
    fun eliminarDetalleMenu_eliminaCorrectamente() = runTest {

        coEvery {
            api.eliminarDetalleMenu(10)
        } returns Response.success<Unit>(204, null)

        repository.eliminarDetalleMenu(10)

        coVerify(exactly = 1) {
            api.eliminarDetalleMenu(10)
        }
    }

    @Test
    fun eliminarDetalleMenu_propagaErrorHttp() {

        coEvery {
            api.eliminarDetalleMenu(10)
        } returns Response.error<Unit>(
            409,
            "Conflicto".toResponseBody()
        )

        val error = assertThrows(HttpException::class.java) {

            runTest {
                repository.eliminarDetalleMenu(10)
            }
        }

        assertEquals(409, error.code())
    }

    @Test
    fun publicarMenu_ejecutaSolicitudCorrectamente() = runTest {

        coEvery {
            api.publicarMenu(4)
        } returns menuPrueba.copy(estado = "PUBLICADO")

        repository.publicarMenu(4)

        coVerify(exactly = 1) {
            api.publicarMenu(4)
        }
    }

    @Test
    fun cerrarMenu_ejecutaSolicitudCorrectamente() = runTest {

        coEvery {
            api.cerrarMenu(4)
        } returns menuPrueba.copy(estado = "CERRADO")

        repository.cerrarMenu(4)

        coVerify(exactly = 1) {
            api.cerrarMenu(4)
        }
    }
}