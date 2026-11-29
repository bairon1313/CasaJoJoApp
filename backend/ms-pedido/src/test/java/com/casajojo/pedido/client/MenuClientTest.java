package com.casajojo.pedido.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.casajojo.pedido.dto.external.MenuDiarioDto;
import com.casajojo.pedido.dto.external.MenuDetalleDto;
import com.casajojo.pedido.exception.BusinessException;
import com.casajojo.pedido.exception.ServicioExternoException;

class MenuClientTest {

    private MockRestServiceServer server;
    private MenuClient menuClient;

    private static final String URL_BASE = "http://localhost:8081";

    private static final LocalDate FECHA_MENU = LocalDate.of(2026, 12, 1);

    private static final Integer ID_MENU = 1;

    private static final String URL_MENU_PUBLICADO = URL_BASE + "/api/menus/publicado?fechaMenu=2026-12-01";

    private static final String URL_DETALLES = URL_BASE + "/api/menu-detalles/menu/1/disponibles";

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl(URL_BASE);

        // Simula las respuestas HTTP de ms-menu.
        server = MockRestServiceServer.bindTo(builder)
                .build();

        menuClient = new MenuClient(builder.build());
    }

    @AfterEach
    void verificarSolicitudes() {

        // Comprueba que se realizaron las solicitudes esperadas.
        server.verify();
    }

    // =============================================
    // CONSULTA DE MENU PUBLICADO
    // =============================================

    @Test
    void obtenerMenuPublicadoDebeRetornarMenu() {

        String respuesta = """
                {
                    "idMenu": 1,
                    "fechaMenu": "2026-12-01",
                    "estado": "PUBLICADO"
                }
                """;

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        respuesta, MediaType.APPLICATION_JSON));

        MenuDiarioDto resultado = menuClient.obtenerMenuPublicado(FECHA_MENU);

        assertNotNull(resultado);
        assertEquals(ID_MENU, resultado.getIdMenu());
        assertEquals(FECHA_MENU, resultado.getFechaMenu());
        assertEquals("PUBLICADO", resultado.getEstado());
    }

    @Test
    void obtenerMenuPublicadoInexistenteDebeLanzarBusinessException() {

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        BusinessException excepcion = assertThrows(
                BusinessException.class,
                () -> menuClient.obtenerMenuPublicado(FECHA_MENU));

        assertEquals(
                "No existe un menú publicado para la fecha indicada",
                excepcion.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {
            "INTERNAL_SERVER_ERROR",
            "SERVICE_UNAVAILABLE"
    })
    void obtenerMenuPublicadoConErrorExternoDebeRechazar(
            HttpStatus estado) {

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(estado));

        ServicioExternoException excepcion = assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerMenuPublicado(FECHA_MENU));

        assertEquals(
                "No fue posible consultar el menú diario",
                excepcion.getMessage());

        assertNotNull(excepcion.getCause());
    }

    @Test
    void obtenerMenuPublicadoConFalloDeConexionDebeRechazar() {

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new IOException("Conexión interrumpida");
                });

        assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerMenuPublicado(FECHA_MENU));
    }

    @Test
    void obtenerMenuPublicadoConRespuestaVaciaDebeRechazar() {

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        ServicioExternoException excepcion = assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerMenuPublicado(FECHA_MENU));

        assertEquals(
                "ms-menu devolvió una respuesta vacía",
                excepcion.getMessage());
    }

    @Test
    void obtenerMenuPublicadoConJsonInvalidoDebeRechazar() {

        server.expect(requestTo(URL_MENU_PUBLICADO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{", MediaType.APPLICATION_JSON));

        assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerMenuPublicado(FECHA_MENU));
    }

    // =============================================
    // CONSULTA DE PLATOS DISPONIBLES
    // =============================================

    @Test
    void obtenerDetallesDisponiblesDebeRetornarLista() {

        String respuesta = """
                [
                    {
                        "idMenuDetalle": 101,
                        "idMenu": 1,
                        "fechaMenu": "2026-12-01",
                        "idPlato": 1,
                        "nombrePlato": "Carne Mechada",
                        "descripcion": "Carne preparada al jugo",
                        "idCategoria": 1,
                        "codigoCategoria": "PROTEINA",
                        "nombreCategoria": "Proteínas",
                        "precioMenu": 4000,
                        "disponible": true
                    },
                    {
                        "idMenuDetalle": 106,
                        "idMenu": 1,
                        "fechaMenu": "2026-12-01",
                        "idPlato": 6,
                        "nombrePlato": "Arroz Primavera",
                        "descripcion": "Arroz con verduras",
                        "idCategoria": 3,
                        "codigoCategoria": "ACOMPAÑAMIENTO",
                        "nombreCategoria": "Acompañamientos",
                        "precioMenu": 1500,
                        "disponible": true
                    }
                ]
                """;

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        respuesta, MediaType.APPLICATION_JSON));

        List<MenuDetalleDto> resultado = menuClient.obtenerDetallesDisponibles(ID_MENU);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        MenuDetalleDto primero = resultado.get(0);

        assertEquals(101, primero.getIdMenuDetalle());
        assertEquals(ID_MENU, primero.getIdMenu());
        assertEquals(FECHA_MENU, primero.getFechaMenu());
        assertEquals(1, primero.getIdPlato());
        assertEquals("Carne Mechada", primero.getNombrePlato());
        assertEquals("Carne preparada al jugo", primero.getDescripcion());
        assertEquals(1, primero.getIdCategoria());
        assertEquals("PROTEINA", primero.getCodigoCategoria());
        assertEquals("Proteínas", primero.getNombreCategoria());
        assertEquals(4000, primero.getPrecioMenu());
        assertTrue(primero.getDisponible());

        MenuDetalleDto segundo = resultado.get(1);

        assertEquals(106, segundo.getIdMenuDetalle());
        assertEquals("Arroz Primavera", segundo.getNombrePlato());
        assertEquals("ACOMPAÑAMIENTO", segundo.getCodigoCategoria());
        assertEquals(1500, segundo.getPrecioMenu());
        assertTrue(segundo.getDisponible());
    }

    @Test
    void obtenerDetallesSinPlatosDebeRetornarListaVacia() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[]", MediaType.APPLICATION_JSON));

        List<MenuDetalleDto> resultado = menuClient.obtenerDetallesDisponibles(ID_MENU);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerDetallesDeMenuInexistenteDebeRechazar() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        BusinessException excepcion = assertThrows(
                BusinessException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));

        assertEquals(
                "El menú seleccionado no existe",
                excepcion.getMessage());
    }

    @Test
    void obtenerDetallesDeMenuNoDisponibleDebeRechazar() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        BusinessException excepcion = assertThrows(
                BusinessException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));

        assertEquals(
                "El menú seleccionado no se encuentra disponible",
                excepcion.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {
            "INTERNAL_SERVER_ERROR",
            "SERVICE_UNAVAILABLE"
    })
    void obtenerDetallesConErrorExternoDebeRechazar(
            HttpStatus estado) {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(estado));

        ServicioExternoException excepcion = assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));

        assertEquals(
                "No fue posible consultar los platos disponibles",
                excepcion.getMessage());

        assertNotNull(excepcion.getCause());
    }

    @Test
    void obtenerDetallesConFalloDeConexionDebeRechazar() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new IOException("Conexión interrumpida");
                });

        assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));
    }

    @Test
    void obtenerDetallesConRespuestaVaciaDebeRechazar() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        ServicioExternoException excepcion = assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));

        assertEquals(
                "ms-menu devolvió una respuesta vacía",
                excepcion.getMessage());
    }

    @Test
    void obtenerDetallesConJsonInvalidoDebeRechazar() {

        server.expect(requestTo(URL_DETALLES))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[{", MediaType.APPLICATION_JSON));

        assertThrows(
                ServicioExternoException.class,
                () -> menuClient.obtenerDetallesDisponibles(ID_MENU));
    }

}