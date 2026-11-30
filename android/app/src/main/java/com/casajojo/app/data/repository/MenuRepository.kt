package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.MenuApiService
import com.casajojo.app.data.remote.RetrofitClient
import com.casajojo.app.data.remote.dto.PlatoRequestDto
import com.casajojo.app.data.remote.dto.PlatoResponseDto
import com.casajojo.app.data.remote.dto.MenuDetalleRequestDto
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioRequestDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.model.Plato
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException

class MenuRepository(
    private val api: MenuApiService = RetrofitClient.menuApi
) {

    // Instancia compartida para las pantallas de la aplicación.
    companion object {
        val instancia: MenuRepository by lazy {
            MenuRepository()
        }
    }

    // Catálogo utilizado por el administrador.
    private val _platos = MutableStateFlow<List<Plato>>(emptyList())
    val platos: StateFlow<List<Plato>> = _platos.asStateFlow()

    // Platos disponibles para el cliente.
    private val _menuDelDia = MutableStateFlow<List<Plato>>(emptyList())
    val menuDelDia: StateFlow<List<Plato>> = _menuDelDia.asStateFlow()

    // Información del menú publicado.
    private val _menuPublicado =
        MutableStateFlow<MenuDiarioResponseDto?>(null)

    val menuPublicado = _menuPublicado.asStateFlow()

    // ==================================================
    // ADMINISTRACIÓN DEL CATÁLOGO
    // ==================================================

    // Recupera el catálogo desde el backend.
    suspend fun cargarPlatos() {

        _platos.value = api.listarPlatos()
            .map { convertirPlato(it) }
    }

    // Registra un plato en la base de datos.
    suspend fun agregarPlato(plato: Plato) {

        api.crearPlato(crearSolicitud(plato))

        cargarPlatos()
    }

    // Actualiza un plato existente.
    suspend fun editarPlato(plato: Plato) {

        api.actualizarPlato(
            plato.id,
            crearSolicitud(plato)
        )

        cargarPlatos()
    }

    // Elimina lógicamente un plato.
    suspend fun eliminarPlato(id: Int) {

        val respuesta = api.eliminarPlato(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        cargarPlatos()
    }

    // Cambia la disponibilidad de un plato del catálogo.
    suspend fun toggleDisponibilidad(id: Int) {

        val plato = _platos.value.firstOrNull {
            it.id == id
        } ?: throw IllegalArgumentException("Plato no encontrado")

        api.cambiarDisponibilidadPlato(
            id,
            !plato.disponible
        )

        cargarPlatos()
    }

    // ==================================================
    // CONSULTA DEL MENÚ PARA EL CLIENTE
    // ==================================================

    // Recupera el menú publicado para una fecha.
    suspend fun cargarMenuDelDia(fecha: String) {

        _menuPublicado.value = null
        _menuDelDia.value = emptyList()

        val menu = try {

            api.obtenerMenuPublicado(fecha)

        } catch (e: HttpException) {

            if (e.code() == 404) return

            throw e
        }

        val detalles = api.listarDetallesDisponibles(
            menu.idMenu
        )

        _menuDelDia.value = detalles.map {
            convertirDetalle(it)
        }

        _menuPublicado.value = menu
    }

    // ==================================================
    // ADMINISTRACIÓN DEL MENÚ DIARIO
    // ==================================================

    // Busca el menú de una jornada, sin importar su estado.
    suspend fun buscarMenuPorFecha(
        fecha: String
    ): MenuDiarioResponseDto? {

        return try {

            api.buscarMenuPorFecha(fecha)

        } catch (e: HttpException) {

            if (e.code() == 404) null else throw e
        }
    }

    // Crea un menú en estado borrador.
    suspend fun crearMenu(
        fecha: String
    ): MenuDiarioResponseDto {

        return api.crearMenu(
            MenuDiarioRequestDto(
                fechaMenu = fecha
            )
        )
    }

    // Recupera todos los platos asociados al menú.
    suspend fun listarDetallesMenu(
        idMenu: Int
    ): List<MenuDetalleResponseDto> {

        return api.listarDetallesMenu(idMenu)
    }

    // Incorpora un plato del catálogo al menú diario.
    suspend fun agregarDetalleMenu(
        idMenu: Int,
        idPlato: Int,
        precio: Int
    ) {

        api.agregarDetalleMenu(
            MenuDetalleRequestDto(
                idMenu = idMenu,
                idPlato = idPlato,
                precioMenu = precio,
                disponible = true
            )
        )
    }

    // Actualiza el precio de un plato dentro del menú.
    suspend fun editarDetalleMenu(
        detalle: MenuDetalleResponseDto,
        precio: Int
    ) {

        api.actualizarDetalleMenu(
            detalle.idMenuDetalle,
            MenuDetalleRequestDto(
                idMenu = detalle.idMenu,
                idPlato = detalle.idPlato,
                precioMenu = precio,
                disponible = detalle.disponible
            )
        )
    }

    // Cambia la disponibilidad de un plato dentro del menú.
    suspend fun cambiarDisponibilidadDetalle(
        idMenuDetalle: Int,
        disponible: Boolean
    ) {

        api.cambiarDisponibilidadDetalle(
            idMenuDetalle,
            disponible
        )
    }

    // Retira un plato del menú diario.
    suspend fun eliminarDetalleMenu(
        idMenuDetalle: Int
    ) {

        val respuesta = api.eliminarDetalleMenu(
            idMenuDetalle
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }

    // Publica el menú para que los clientes puedan consultarlo.
    suspend fun publicarMenu(idMenu: Int) {

        api.publicarMenu(idMenu)
    }

    // Cierra el menú e impide nuevos pedidos para la jornada.
    suspend fun cerrarMenu(idMenu: Int) {

        api.cerrarMenu(idMenu)
    }

    // ==================================================
    // CONVERSIÓN DE MODELOS Y DTO
    // ==================================================

    // Construye la solicitud utilizando la categoría real.
    private suspend fun crearSolicitud(
        plato: Plato
    ): PlatoRequestDto {

        val categoria = when (plato.categoria.uppercase()) {

            "GUISO" -> "FONDO"

            "ACOMPANAMIENTO" -> "ACOMPAÑAMIENTO"

            else -> plato.categoria.uppercase()
        }

        val categoriaRemota = api.listarCategoriasActivas()
            .firstOrNull {
                it.codigoCategoria == categoria
            } ?: throw IllegalArgumentException(
            "Categoría no válida"
        )

        return PlatoRequestDto(
            idCategoria = categoriaRemota.idCategoria,
            nombrePlato = plato.nombre,
            descripcion = plato.descripcion,
            precioPlato = plato.precio,
            disponible = plato.disponible
        )
    }

    // Convierte un plato del catálogo al modelo Android.
    private fun convertirPlato(
        dto: PlatoResponseDto
    ): Plato {

        return Plato(
            id = dto.idPlato,
            nombre = dto.nombrePlato,
            descripcion = dto.descripcion,
            precio = dto.precioPlato,
            categoria = dto.codigoCategoria,
            disponible = dto.disponible
        )
    }

    // Convierte un detalle del menú al modelo Android.
    private fun convertirDetalle(
        dto: MenuDetalleResponseDto
    ): Plato {

        return Plato(
            id = dto.idPlato,
            nombre = dto.nombrePlato,
            descripcion = dto.descripcion,
            precio = dto.precioMenu,
            categoria = dto.codigoCategoria,
            disponible = dto.disponible,
            idMenuDetalle = dto.idMenuDetalle,
            idMenu = dto.idMenu
        )
    }
}