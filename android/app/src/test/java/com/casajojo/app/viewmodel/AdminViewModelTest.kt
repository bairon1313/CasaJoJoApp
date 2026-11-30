package com.casajojo.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.repository.MenuRepository
import com.casajojo.app.model.Plato
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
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
class AdminViewModelTest {

    private val repository = mockk<MenuRepository>()
    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: AdminViewModel

    private val fechaPrueba = LocalDate.of(2026, 12, 1)

    private val platoPrueba = Plato(
        id = 1,
        nombre = "Carne Mechada",
        descripcion = "Carne preparada",
        precio = 4000,
        categoria = "PROTEINA",
        disponible = true
    )

    private val menuPrueba = MenuDiarioResponseDto(
        idMenu = 4,
        fechaMenu = fechaPrueba.toString(),
        estado = "BORRADOR"
    )

    private val detallePrueba = MenuDetalleResponseDto(
        idMenuDetalle = 10,
        idMenu = 4,
        fechaMenu = fechaPrueba.toString(),
        idPlato = 1,
        nombrePlato = "Carne Mechada",
        descripcion = "Carne preparada",
        idCategoria = 1,
        codigoCategoria = "PROTEINA",
        nombreCategoria = "Proteínas",
        precioMenu = 4000,
        disponible = true
    )

    private val platosSimulados =
        MutableStateFlow<List<Plato>>(listOf(platoPrueba))

    private var menuSimulado: MenuDiarioResponseDto? = null

    private var detallesSimulados =
        emptyList<MenuDetalleResponseDto>()

    @Before
    fun configurar() {

        Dispatchers.setMain(dispatcher)

        every {
            repository.platos
        } returns platosSimulados

        coEvery {
            repository.cargarPlatos()
        } returns Unit

        coEvery {
            repository.buscarMenuPorFecha(any())
        } coAnswers {
            menuSimulado
        }

        coEvery {
            repository.listarDetallesMenu(any())
        } coAnswers {
            detallesSimulados
        }

        coEvery {
            repository.agregarPlato(any())
        } returns Unit

        coEvery {
            repository.editarPlato(any())
        } returns Unit

        coEvery {
            repository.eliminarPlato(any())
        } returns Unit

        coEvery {
            repository.toggleDisponibilidad(any())
        } returns Unit

        coEvery {
            repository.crearMenu(any())
        } coAnswers {

            val nuevoMenu = menuPrueba.copy(
                fechaMenu = firstArg<String>()
            )

            menuSimulado = nuevoMenu

            nuevoMenu
        }

        coEvery {
            repository.agregarDetalleMenu(any(), any(), any())
        } coAnswers {

            detallesSimulados = detallesSimulados +
                    detallePrueba.copy(
                        idMenu = firstArg<Int>(),
                        idPlato = secondArg<Int>(),
                        precioMenu = thirdArg<Int>()
                    )
        }

        coEvery {
            repository.editarDetalleMenu(any(), any())
        } coAnswers {

            val detalle = firstArg<MenuDetalleResponseDto>()
            val precio = secondArg<Int>()

            detallesSimulados = detallesSimulados.map {

                if (it.idMenuDetalle == detalle.idMenuDetalle) {
                    it.copy(precioMenu = precio)
                } else {
                    it
                }
            }
        }

        coEvery {
            repository.eliminarDetalleMenu(any())
        } coAnswers {

            val idDetalle = firstArg<Int>()

            detallesSimulados = detallesSimulados.filter {
                it.idMenuDetalle != idDetalle
            }
        }

        coEvery {
            repository.cambiarDisponibilidadDetalle(any(), any())
        } coAnswers {

            val idDetalle = firstArg<Int>()
            val disponible = secondArg<Boolean>()

            detallesSimulados = detallesSimulados.map {

                if (it.idMenuDetalle == idDetalle) {
                    it.copy(disponible = disponible)
                } else {
                    it
                }
            }
        }

        coEvery {
            repository.publicarMenu(any())
        } coAnswers {

            menuSimulado = menuSimulado?.copy(
                estado = "PUBLICADO"
            )
        }

        coEvery {
            repository.cerrarMenu(any())
        } coAnswers {

            menuSimulado = menuSimulado?.copy(
                estado = "CERRADO"
            )
        }

        viewModel = AdminViewModel(repository)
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

    // Configura una jornada para las pruebas del menú.
    private fun prepararMenu(
        estado: String = "BORRADOR",
        detalles: List<MenuDetalleResponseDto> =
            listOf(detallePrueba)
    ) {

        menuSimulado = menuPrueba.copy(
            estado = estado
        )

        detallesSimulados = detalles

        viewModel.seleccionarFecha(fechaPrueba)
    }

    // ==================================================
    // CONSULTA DE DATOS
    // ==================================================

    @Test
    fun estadoInicial_esCorrecto() = runTest {

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.mensaje.value)
        assertNull(viewModel.menuActual.value)
        assertTrue(viewModel.detalles.value.isEmpty())
        assertTrue(viewModel.jornadaConsultada.value)
    }

    @Test
    fun cargarPlatos_consultaCatalogoAlIniciar() = runTest {

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.cargarPlatos()
        }

        assertEquals(
            listOf(platoPrueba),
            viewModel.listaPlatos.value
        )
    }

    @Test
    fun cargarPlatos_permiteActualizar() = runTest {

        advanceUntilIdle()

        viewModel.cargarPlatos()

        advanceUntilIdle()

        coVerify(exactly = 2) {
            repository.cargarPlatos()
        }
    }

    @Test
    fun seleccionarFecha_actualizaJornada() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        assertEquals(
            fechaPrueba,
            viewModel.fechaSeleccionada.value
        )

        assertEquals(
            menuPrueba,
            viewModel.menuActual.value
        )

        assertEquals(
            listOf(detallePrueba),
            viewModel.detalles.value
        )

        assertTrue(viewModel.jornadaConsultada.value)
    }

    @Test
    fun seleccionarFecha_limpiaMenuAnterior() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        menuSimulado = null
        detallesSimulados = emptyList()

        viewModel.seleccionarFecha(
            fechaPrueba.plusDays(1)
        )

        advanceUntilIdle()

        assertNull(viewModel.menuActual.value)
        assertTrue(viewModel.detalles.value.isEmpty())
    }

    @Test
    fun seleccionarFecha_impideCambioDuranteCarga() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } coAnswers {
            delay(1000)
        }

        val fechaOriginal =
            viewModel.fechaSeleccionada.value

        viewModel.cargarPlatos()

        viewModel.seleccionarFecha(
            fechaOriginal.plusDays(1)
        )

        assertEquals(
            fechaOriginal,
            viewModel.fechaSeleccionada.value
        )

        advanceUntilIdle()
    }

    // ==================================================
    // VALIDACIONES DEL CATÁLOGO
    // ==================================================

    @Test
    fun agregarPlato_rechazaNombreVacio() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "",
            "Descripción",
            4000,
            "PROTEINA"
        )

        assertEquals(
            "Ingresa el nombre del plato",
            viewModel.error.value
        )

        coVerify(exactly = 0) {
            repository.agregarPlato(any())
        }
    }

    @Test
    fun agregarPlato_rechazaNombreConEspacios() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "   ",
            "",
            4000,
            "PROTEINA"
        )

        assertEquals(
            "Ingresa el nombre del plato",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlato_rechazaNombreDemasiadoLargo() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "A".repeat(101),
            "",
            4000,
            "PROTEINA"
        )

        assertEquals(
            "El nombre no puede superar los 100 caracteres",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlato_rechazaDescripcionDemasiadoLarga() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "Carne",
            "A".repeat(501),
            4000,
            "PROTEINA"
        )

        assertEquals(
            "La descripción no puede superar los 500 caracteres",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlato_rechazaPrecioNegativo() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "Carne",
            "",
            -100,
            "PROTEINA"
        )

        assertEquals(
            "Ingresa un precio válido",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlato_rechazaCategoriaVacia() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "Carne",
            "",
            4000,
            ""
        )

        assertEquals(
            "Selecciona una categoría",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlato_aceptaDatosValidos() = runTest {

        advanceUntilIdle()

        val solicitud = slot<Plato>()

        coEvery {
            repository.agregarPlato(capture(solicitud))
        } returns Unit

        var callbackEjecutado = false

        viewModel.agregarPlato(
            nombre = "  Carne Mechada  ",
            descripcion = "  Carne preparada  ",
            precio = 4000,
            categoria = "PROTEINA",
            onExito = {
                callbackEjecutado = true
            }
        )

        advanceUntilIdle()

        assertEquals(
            "Carne Mechada",
            solicitud.captured.nombre
        )

        assertEquals(
            "Carne preparada",
            solicitud.captured.descripcion
        )

        assertEquals(4000, solicitud.captured.precio)
        assertTrue(solicitud.captured.disponible)
        assertTrue(callbackEjecutado)

        assertEquals(
            "Plato registrado correctamente",
            viewModel.mensaje.value
        )

        assertNull(viewModel.error.value)
    }

    @Test
    fun agregarPlato_aceptaLimitesValidos() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            nombre = "A".repeat(100),
            descripcion = "A".repeat(500),
            precio = 0,
            categoria = "PROTEINA"
        )

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.agregarPlato(any())
        }

        assertNull(viewModel.error.value)
    }

    @Test
    fun editarPlato_rechazaDatosInvalidos() = runTest {

        advanceUntilIdle()

        viewModel.editarPlato(
            platoPrueba.copy(precio = -1)
        )

        assertEquals(
            "Ingresa un precio válido",
            viewModel.error.value
        )

        coVerify(exactly = 0) {
            repository.editarPlato(any())
        }
    }

    @Test
    fun editarPlato_actualizaCorrectamente() = runTest {

        advanceUntilIdle()

        val platoEditado = platoPrueba.copy(
            precio = 4500
        )

        var callbackEjecutado = false

        viewModel.editarPlato(platoEditado) {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.editarPlato(platoEditado)
        }

        assertTrue(callbackEjecutado)

        assertEquals(
            "Plato actualizado correctamente",
            viewModel.mensaje.value
        )
    }

    @Test
    fun eliminarPlato_ejecutaOperacion() = runTest {

        advanceUntilIdle()

        viewModel.eliminarPlato(1)

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.eliminarPlato(1)
        }

        assertEquals(
            "Plato desactivado correctamente",
            viewModel.mensaje.value
        )
    }

    @Test
    fun toggleDisponibilidad_ejecutaOperacion() = runTest {

        advanceUntilIdle()

        viewModel.toggleDisponibilidad(1)

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.toggleDisponibilidad(1)
        }

        assertEquals(
            "Disponibilidad actualizada",
            viewModel.mensaje.value
        )
    }

    // ==================================================
    // ADMINISTRACIÓN DEL MENÚ
    // ==================================================

    @Test
    fun crearMenu_requiereJornadaConsultada() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.buscarMenuPorFecha(any())
        } throws crearErrorHttp(503)

        viewModel.seleccionarFecha(fechaPrueba)

        advanceUntilIdle()

        assertFalse(viewModel.jornadaConsultada.value)

        viewModel.crearMenu()

        advanceUntilIdle()

        coVerify(exactly = 0) {
            repository.crearMenu(any())
        }

        assertNull(viewModel.menuActual.value)
    }

    @Test
    fun crearMenu_registraMenuBorrador() = runTest {

        advanceUntilIdle()

        viewModel.seleccionarFecha(fechaPrueba)

        advanceUntilIdle()

        viewModel.crearMenu()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.crearMenu(
                fechaPrueba.toString()
            )
        }

        assertEquals(
            "BORRADOR",
            viewModel.menuActual.value?.estado
        )

        assertEquals(
            "Menú creado en estado borrador",
            viewModel.mensaje.value
        )
    }

    @Test
    fun crearMenu_impideDuplicarMenu() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        viewModel.crearMenu()

        advanceUntilIdle()

        coVerify(exactly = 0) {
            repository.crearMenu(any())
        }
    }

    @Test
    fun agregarPlatoAlMenu_requiereMenuExistente() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlatoAlMenu(
            platoPrueba,
            4000
        )

        coVerify(exactly = 0) {
            repository.agregarDetalleMenu(any(), any(), any())
        }
    }

    @Test
    fun agregarPlatoAlMenu_rechazaMenuPublicado() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.agregarPlatoAlMenu(
            platoPrueba,
            4000
        )

        assertEquals(
            "El menú debe estar en borrador",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlatoAlMenu_rechazaPlatoNoDisponible() = runTest {

        advanceUntilIdle()

        prepararMenu(detalles = emptyList())

        advanceUntilIdle()

        viewModel.agregarPlatoAlMenu(
            platoPrueba.copy(disponible = false),
            4000
        )

        assertEquals(
            "El plato o su precio no son válidos",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlatoAlMenu_rechazaPrecioNegativo() = runTest {

        advanceUntilIdle()

        prepararMenu(detalles = emptyList())

        advanceUntilIdle()

        viewModel.agregarPlatoAlMenu(
            platoPrueba,
            -100
        )

        assertEquals(
            "El plato o su precio no son válidos",
            viewModel.error.value
        )
    }

    @Test
    fun agregarPlatoAlMenu_rechazaDuplicados() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        viewModel.agregarPlatoAlMenu(
            platoPrueba,
            4000
        )

        assertEquals(
            "El plato ya pertenece al menú",
            viewModel.error.value
        )

        coVerify(exactly = 0) {
            repository.agregarDetalleMenu(any(), any(), any())
        }
    }

    @Test
    fun agregarPlatoAlMenu_registraDetalle() = runTest {

        advanceUntilIdle()

        prepararMenu(detalles = emptyList())

        advanceUntilIdle()

        var callbackEjecutado = false

        viewModel.agregarPlatoAlMenu(
            platoPrueba,
            3500
        ) {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.agregarDetalleMenu(4, 1, 3500)
        }

        assertEquals(
            3500,
            viewModel.detalles.value.first().precioMenu
        )

        assertTrue(callbackEjecutado)

        assertEquals(
            "Plato incorporado al menú",
            viewModel.mensaje.value
        )
    }

    @Test
    fun editarPrecioMenu_rechazaMenuPublicado() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.editarPrecioMenu(
            detallePrueba,
            4500
        )

        coVerify(exactly = 0) {
            repository.editarDetalleMenu(any(), any())
        }
    }

    @Test
    fun editarPrecioMenu_rechazaPrecioNegativo() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        viewModel.editarPrecioMenu(
            detallePrueba,
            -1
        )

        assertEquals(
            "Ingresa un precio válido",
            viewModel.error.value
        )
    }

    @Test
    fun editarPrecioMenu_actualizaDetalle() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        var callbackEjecutado = false

        viewModel.editarPrecioMenu(
            detallePrueba,
            4500
        ) {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        assertEquals(
            4500,
            viewModel.detalles.value.first().precioMenu
        )

        assertTrue(callbackEjecutado)

        assertEquals(
            "Precio del menú actualizado",
            viewModel.mensaje.value
        )
    }

    @Test
    fun eliminarDetalle_rechazaMenuPublicado() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.eliminarDetalle(10)

        coVerify(exactly = 0) {
            repository.eliminarDetalleMenu(any())
        }
    }

    @Test
    fun eliminarDetalle_retiraPlatoDelMenu() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        viewModel.eliminarDetalle(10)

        advanceUntilIdle()

        assertTrue(viewModel.detalles.value.isEmpty())

        assertEquals(
            "Plato retirado del menú",
            viewModel.mensaje.value
        )
    }

    @Test
    fun cambiarDisponibilidadDetalle_requiereMenu() = runTest {

        advanceUntilIdle()

        viewModel.cambiarDisponibilidadDetalle(
            detallePrueba
        )

        coVerify(exactly = 0) {
            repository.cambiarDisponibilidadDetalle(any(), any())
        }
    }

    @Test
    fun cambiarDisponibilidadDetalle_rechazaMenuCerrado() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "CERRADO")

        advanceUntilIdle()

        viewModel.cambiarDisponibilidadDetalle(
            detallePrueba
        )

        coVerify(exactly = 0) {
            repository.cambiarDisponibilidadDetalle(any(), any())
        }
    }

    @Test
    fun cambiarDisponibilidadDetalle_desactivaPlato() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.cambiarDisponibilidadDetalle(
            detallePrueba
        )

        advanceUntilIdle()

        assertFalse(
            viewModel.detalles.value.first().disponible
        )

        coVerify(exactly = 1) {
            repository.cambiarDisponibilidadDetalle(10, false)
        }

        assertEquals(
            "Disponibilidad del menú actualizada",
            viewModel.mensaje.value
        )
    }

    @Test
    fun cambiarDisponibilidadDetalle_activaPlato() = runTest {

        advanceUntilIdle()

        val detalleInactivo = detallePrueba.copy(
            disponible = false
        )

        prepararMenu(
            detalles = listOf(detalleInactivo)
        )

        advanceUntilIdle()

        viewModel.cambiarDisponibilidadDetalle(
            detalleInactivo
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.detalles.value.first().disponible
        )
    }

    // ==================================================
    // PUBLICACIÓN Y CIERRE DEL MENÚ
    // ==================================================

    @Test
    fun publicarMenu_requiereMenuExistente() = runTest {

        advanceUntilIdle()

        viewModel.publicarMenu()

        coVerify(exactly = 0) {
            repository.publicarMenu(any())
        }
    }

    @Test
    fun publicarMenu_rechazaMenuYaPublicado() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.publicarMenu()

        coVerify(exactly = 0) {
            repository.publicarMenu(any())
        }
    }

    @Test
    fun publicarMenu_rechazaMenuVacio() = runTest {

        advanceUntilIdle()

        prepararMenu(detalles = emptyList())

        advanceUntilIdle()

        viewModel.publicarMenu()

        assertEquals(
            "Agrega al menos un plato disponible",
            viewModel.error.value
        )
    }

    @Test
    fun publicarMenu_rechazaDetallesNoDisponibles() = runTest {

        advanceUntilIdle()

        prepararMenu(
            detalles = listOf(
                detallePrueba.copy(disponible = false)
            )
        )

        advanceUntilIdle()

        viewModel.publicarMenu()

        assertEquals(
            "Agrega al menos un plato disponible",
            viewModel.error.value
        )
    }

    @Test
    fun publicarMenu_rechazaPlatoInactivoEnCatalogo() = runTest {

        advanceUntilIdle()

        platosSimulados.value = listOf(
            platoPrueba.copy(disponible = false)
        )

        prepararMenu()

        advanceUntilIdle()

        viewModel.publicarMenu()

        assertEquals(
            "Agrega al menos un plato disponible",
            viewModel.error.value
        )
    }

    @Test
    fun publicarMenu_rechazaPlatoAusenteDelCatalogo() = runTest {

        advanceUntilIdle()

        platosSimulados.value = listOf(
            platoPrueba.copy(id = 99)
        )

        prepararMenu()

        advanceUntilIdle()

        viewModel.publicarMenu()

        assertEquals(
            "Agrega al menos un plato disponible",
            viewModel.error.value
        )
    }

    @Test
    fun publicarMenu_publicaCorrectamente() = runTest {

        advanceUntilIdle()

        prepararMenu()

        advanceUntilIdle()

        viewModel.publicarMenu()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.publicarMenu(4)
        }

        assertEquals(
            "PUBLICADO",
            viewModel.menuActual.value?.estado
        )

        assertEquals(
            "Menú publicado correctamente",
            viewModel.mensaje.value
        )
    }

    @Test
    fun cerrarMenu_requiereMenuExistente() = runTest {

        advanceUntilIdle()

        viewModel.cerrarMenu()

        coVerify(exactly = 0) {
            repository.cerrarMenu(any())
        }
    }

    @Test
    fun cerrarMenu_rechazaMenuBorrador() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "BORRADOR")

        advanceUntilIdle()

        viewModel.cerrarMenu()

        coVerify(exactly = 0) {
            repository.cerrarMenu(any())
        }
    }

    @Test
    fun cerrarMenu_cierraCorrectamente() = runTest {

        advanceUntilIdle()

        prepararMenu(estado = "PUBLICADO")

        advanceUntilIdle()

        viewModel.cerrarMenu()

        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.cerrarMenu(4)
        }

        assertEquals(
            "CERRADO",
            viewModel.menuActual.value?.estado
        )

        assertEquals(
            "Menú cerrado correctamente",
            viewModel.mensaje.value
        )
    }

    // ==================================================
    // MANEJO DE ERRORES Y CORRUTINAS
    // ==================================================

    @Test
    fun cargarPlatos_controlaEstadoDeCarga() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } coAnswers {
            delay(1000)
        }

        viewModel.cargarPlatos()

        assertTrue(viewModel.cargando.value)

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarPlatos_impideOperacionesSimultaneas() = runTest {

        advanceUntilIdle()

        viewModel.cargarPlatos()
        viewModel.cargarPlatos()
        viewModel.cargarPlatos()

        advanceUntilIdle()

        coVerify(exactly = 2) {
            repository.cargarPlatos()
        }
    }

    @Test
    fun cargarPlatos_manejaErroresHttp() = runTest {

        advanceUntilIdle()

        val errores = mapOf(
            400 to "Operación no permitida o datos inválidos",
            404 to "El recurso no fue encontrado",
            409 to "Existe un conflicto con los datos registrados",
            503 to "Servicio temporalmente no disponible",
            500 to "Error del servidor: 500"
        )

        errores.forEach { (codigo, mensaje) ->

            coEvery {
                repository.cargarPlatos()
            } throws crearErrorHttp(codigo)

            viewModel.cargarPlatos()

            advanceUntilIdle()

            assertEquals(
                mensaje,
                viewModel.error.value
            )

            assertFalse(viewModel.cargando.value)
        }
    }

    @Test
    fun cargarPlatos_manejaErrorDeConexion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } throws IOException("Sin conexion")

        viewModel.cargarPlatos()

        advanceUntilIdle()

        assertEquals(
            "No se pudo confirmar la operación. Actualiza los datos antes de reintentar.",
            viewModel.error.value
        )

        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarPlatos_manejaErrorInesperado() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } throws IllegalStateException("Error de prueba")

        viewModel.cargarPlatos()

        advanceUntilIdle()

        assertEquals(
            "Error de prueba",
            viewModel.error.value
        )
    }

    @Test
    fun cargarPlatos_manejaErrorSinMensaje() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } throws IllegalStateException()

        viewModel.cargarPlatos()

        advanceUntilIdle()

        assertEquals(
            "Error inesperado",
            viewModel.error.value
        )
    }

    @Test
    fun cargarPlatos_manejaCancelacion() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } throws CancellationException("Cancelado")

        viewModel.cargarPlatos()

        advanceUntilIdle()

        assertFalse(viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun agregarPlato_noEjecutaCallbackSiFalla() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.agregarPlato(any())
        } throws crearErrorHttp(409)

        var callbackEjecutado = false

        viewModel.agregarPlato(
            "Carne Mechada",
            "",
            4000,
            "PROTEINA"
        ) {
            callbackEjecutado = true
        }

        advanceUntilIdle()

        assertFalse(callbackEjecutado)
        assertNull(viewModel.mensaje.value)

        assertEquals(
            "Existe un conflicto con los datos registrados",
            viewModel.error.value
        )
    }

    @Test
    fun consultarJornada_manejaErrorAlConsultar() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.buscarMenuPorFecha(any())
        } throws crearErrorHttp(503)

        viewModel.seleccionarFecha(fechaPrueba)

        advanceUntilIdle()

        assertFalse(viewModel.jornadaConsultada.value)
        assertNull(viewModel.menuActual.value)

        assertEquals(
            "Servicio temporalmente no disponible",
            viewModel.error.value
        )
    }

    @Test
    fun limpiarError_eliminaMensaje() = runTest {

        advanceUntilIdle()

        viewModel.agregarPlato(
            "",
            "",
            4000,
            "PROTEINA"
        )

        viewModel.limpiarError()

        assertNull(viewModel.error.value)
    }

    @Test
    fun cargarPlatos_permiteReintentar() = runTest {

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } throws IOException("Sin conexion")

        viewModel.cargarPlatos()

        advanceUntilIdle()

        coEvery {
            repository.cargarPlatos()
        } returns Unit

        viewModel.cargarPlatos()

        advanceUntilIdle()

        assertNull(viewModel.error.value)
        assertFalse(viewModel.cargando.value)
        assertTrue(viewModel.jornadaConsultada.value)
    }
}