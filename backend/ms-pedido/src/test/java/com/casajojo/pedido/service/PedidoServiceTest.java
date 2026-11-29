package com.casajojo.pedido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.casajojo.pedido.client.MenuClient;
import com.casajojo.pedido.dto.external.MenuDetalleDto;
import com.casajojo.pedido.dto.external.MenuDiarioDto;
import com.casajojo.pedido.dto.request.PedidoDetalleRequest;
import com.casajojo.pedido.dto.request.PedidoRequest;
import com.casajojo.pedido.dto.response.PedidoResponse;
import com.casajojo.pedido.entity.Cliente;
import com.casajojo.pedido.entity.Pedido;
import com.casajojo.pedido.entity.PedidoDetalle;
import com.casajojo.pedido.exception.BusinessException;
import com.casajojo.pedido.exception.ResourceNotFoundException;
import com.casajojo.pedido.exception.ServicioExternoException;
import com.casajojo.pedido.mapper.PedidoDetalleMapper;
import com.casajojo.pedido.mapper.PedidoMapper;
import com.casajojo.pedido.repository.ClienteRepository;
import com.casajojo.pedido.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private MenuClient menuClient;

    private PedidoMapper pedidoMapper;
    private PedidoDetalleMapper pedidoDetalleMapper;
    private PedidoService pedidoService;

    private Cliente clienteActivo;
    private Clock clock;

    private static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    private static final LocalDate FECHA_MENU = LocalDate.of(2026, 12, 1);

    private static final Integer ID_MENU = 1;

    @BeforeEach
    void setUp() {

        pedidoDetalleMapper = new PedidoDetalleMapper();
        pedidoMapper = new PedidoMapper(pedidoDetalleMapper);

        clienteActivo = new Cliente(
                1, "Juan Pérez", "+56912345678", true);

        configurarHora(LocalTime.of(10, 0));
    }

    // =============================================
    // DATOS AUXILIARES DE PRUEBA
    // =============================================

    private void configurarHora(LocalTime hora) {

        Instant instante = ZonedDateTime.of(
                FECHA_MENU, hora, ZONA_CHILE).toInstant();

        clock = Clock.fixed(instante, ZONA_CHILE);

        pedidoService = new PedidoService(
                pedidoRepository,
                clienteRepository,
                pedidoMapper,
                pedidoDetalleMapper,
                menuClient,
                clock);
    }

    private PedidoRequest crearPedidoRequest() {

        PedidoRequest request = new PedidoRequest();

        request.setIdCliente(1);
        request.setIdMenu(ID_MENU);
        request.setFechaMenu(FECHA_MENU);
        request.setTipoCombinacion("ESTANDAR");
        request.setPorcionDobleEnsalada(false);
        request.setHoraRetiro(LocalTime.of(13, 0));
        request.setObservaciones("Sin sal");

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, 1),
                new PedidoDetalleRequest(106, 1)));

        return request;
    }

    private MenuDiarioDto crearMenuPublicado() {

        MenuDiarioDto menu = new MenuDiarioDto();

        menu.setIdMenu(ID_MENU);
        menu.setFechaMenu(FECHA_MENU);
        menu.setEstado("PUBLICADO");

        return menu;
    }

    private MenuDetalleDto crearDetalleMenu(
            int idMenuDetalle,
            int idPlato,
            String nombre,
            String categoria,
            int precio) {

        MenuDetalleDto detalle = new MenuDetalleDto();

        detalle.setIdMenuDetalle(idMenuDetalle);
        detalle.setIdMenu(ID_MENU);
        detalle.setFechaMenu(FECHA_MENU);
        detalle.setIdPlato(idPlato);
        detalle.setNombrePlato(nombre);
        detalle.setCodigoCategoria(categoria);
        detalle.setPrecioMenu(precio);
        detalle.setDisponible(true);

        return detalle;
    }

    private MenuDetalleDto crearProteina() {

        return crearDetalleMenu(
                101, 1, "Carne Mechada",
                "PROTEINA", 4000);
    }

    private MenuDetalleDto crearAcompanamiento() {

        return crearDetalleMenu(
                106, 6, "Arroz Primavera",
                "ACOMPAÑAMIENTO", 1500);
    }

    private Pedido crearPedidoEntidad(
            Integer id, String estado) {

        Pedido pedido = pedidoMapper.toEntity(
                crearPedidoRequest(), clienteActivo, 5500L);

        pedido.setIdPedido(id);
        pedido.setEstado(estado);
        pedido.setFechaCreacion(Instant.now(clock));
        pedido.setFechaActualizacion(Instant.now(clock));
        pedido.setVersion(0L);

        PedidoDetalle proteina = pedidoDetalleMapper.toEntity(
                new PedidoDetalleRequest(101, 1),
                pedido,
                1,
                "Carne Mechada",
                "PROTEINA",
                4000);

        proteina.setIdPedidoDetalle(1);

        PedidoDetalle acompanamiento = pedidoDetalleMapper.toEntity(
                new PedidoDetalleRequest(106, 1),
                pedido,
                6,
                "Arroz Primavera",
                "ACOMPAÑAMIENTO",
                1500);

        acompanamiento.setIdPedidoDetalle(2);

        pedido.getDetalles().add(proteina);
        pedido.getDetalles().add(acompanamiento);

        return pedido;
    }

    // Simula un cliente activo.
    private void simularClienteActivo() {

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(clienteActivo));
    }

    // Simula el menu publicado y sus platos disponibles.
    private void simularMenuDisponible(
            List<MenuDetalleDto> detalles) {

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenReturn(crearMenuPublicado());

        when(menuClient.obtenerDetallesDisponibles(ID_MENU))
                .thenReturn(detalles);
    }

    // Simula el guardado sin conectarse a PostgreSQL.
    private void simularGuardado() {

        when(pedidoRepository.saveAndFlush(any(Pedido.class)))
                .thenAnswer(inv -> {

                    Pedido pedido = inv.getArgument(0);

                    if (pedido.getIdPedido() == null) {
                        pedido.setIdPedido(10);
                    }

                    return pedido;
                });
    }

    private void verificarSinGuardado() {

        verify(pedidoRepository, never())
                .saveAndFlush(any(Pedido.class));
    }

    // =============================================
    // LISTADO DE PEDIDOS
    // =============================================

    @Test
    void listarPedidosDebeRetornarResultados() {

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        when(pedidoRepository
                .findAllByOrderByFechaMenuDescHoraRetiroAsc())
                .thenReturn(List.of(pedido));

        List<PedidoResponse> resultado = pedidoService.listarPedidos();

        assertEquals(1, resultado.size());
        assertEquals(FECHA_MENU, resultado.get(0).getFechaMenu());
        assertEquals(LocalTime.of(13, 0),
                resultado.get(0).getHoraRetiro());
    }

    @Test
    void listarPedidosSinRegistrosDebeRetornarListaVacia() {

        when(pedidoRepository
                .findAllByOrderByFechaMenuDescHoraRetiroAsc())
                .thenReturn(List.of());

        assertTrue(pedidoService.listarPedidos().isEmpty());
    }

    @Test
    void listarPedidosPorEstadoDebeNormalizarEstado() {

        Pedido pedido = crearPedidoEntidad(
                1, "EN_PREPARACION");

        when(pedidoRepository
                .findByEstadoOrderByFechaMenuDescHoraRetiroAsc(
                        "EN_PREPARACION"))
                .thenReturn(List.of(pedido));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorEstado(
                " en_preparacion ");

        assertEquals(1, resultado.size());
        assertEquals("EN_PREPARACION",
                resultado.get(0).getEstado());
    }

    @Test
    void listarPedidosCanceladosDebeRetornarResultados() {

        when(pedidoRepository
                .findByEstadoOrderByFechaMenuDescHoraRetiroAsc(
                        "CANCELADO"))
                .thenReturn(List.of(
                        crearPedidoEntidad(1, "CANCELADO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorEstado("CANCELADO");

        assertEquals(1, resultado.size());
        assertEquals("CANCELADO", resultado.get(0).getEstado());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "PENDIENTE", "FINALIZADO" })
    void listarPedidosConEstadoInvalidoDebeRechazar(
            String estado) {

        assertThrows(BusinessException.class,
                () -> pedidoService.listarPedidosPorEstado(estado));

        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void listarPedidosPorClienteDebeRetornarHistorial() {

        when(clienteRepository.existsById(1))
                .thenReturn(true);

        when(pedidoRepository
                .findByCliente_IdClienteOrderByFechaCreacionDesc(1))
                .thenReturn(List.of(
                        crearPedidoEntidad(1, "ENTREGADO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorCliente(1);

        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getIdCliente());
    }

    @Test
    void listarPedidosPorClienteInexistenteDebeRechazar() {

        when(clienteRepository.existsById(99))
                .thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.listarPedidosPorCliente(99));

        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void listarPedidosPorJornadaDebeRetornarResultados() {

        when(pedidoRepository
                .findByFechaMenuOrderByHoraRetiroAsc(FECHA_MENU))
                .thenReturn(List.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorJornada(FECHA_MENU);

        assertEquals(1, resultado.size());
        assertEquals(FECHA_MENU, resultado.get(0).getFechaMenu());
    }

    @Test
    void listarPedidosPorJornadaNulaDebeRechazar() {

        assertThrows(BusinessException.class,
                () -> pedidoService.listarPedidosPorJornada(null));

        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void listarPedidosPorJornadaYEstadoDebeFiltrar() {

        when(pedidoRepository
                .findByFechaMenuAndEstadoOrderByHoraRetiroAsc(
                        FECHA_MENU, "LISTO"))
                .thenReturn(List.of(
                        crearPedidoEntidad(1, "LISTO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorJornadaYEstado(
                FECHA_MENU, "listo");

        assertEquals(1, resultado.size());
        assertEquals("LISTO", resultado.get(0).getEstado());
    }

    @Test
    void listarPedidosPorJornadaYEstadoConFechaNulaDebeRechazar() {

        assertThrows(BusinessException.class,
                () -> pedidoService.listarPedidosPorJornadaYEstado(
                        null, "LISTO"));

        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void listarPedidosOperativosSinFechaDebeUtilizarHoy() {

        List<String> estados = List.of(
                "RECIBIDO", "EN_PREPARACION", "LISTO");

        when(pedidoRepository
                .findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
                        FECHA_MENU, estados))
                .thenReturn(List.of(
                        crearPedidoEntidad(1, "RECIBIDO"),
                        crearPedidoEntidad(2, "LISTO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosOperativos(null);

        assertEquals(2, resultado.size());

        verify(pedidoRepository)
                .findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
                        FECHA_MENU, estados);
    }

    @Test
    void listarPedidosOperativosConFechaDebeUtilizarFechaIndicada() {

        LocalDate fecha = FECHA_MENU.plusDays(1);

        List<String> estados = List.of(
                "RECIBIDO", "EN_PREPARACION", "LISTO");

        when(pedidoRepository
                .findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
                        fecha, estados))
                .thenReturn(List.of());

        assertTrue(
                pedidoService.listarPedidosOperativos(fecha).isEmpty());

        verify(pedidoRepository)
                .findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
                        fecha, estados);
    }

    @Test
    void buscarPedidoPorIdDebeRetornarPedido() {

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        PedidoResponse resultado = pedidoService.buscarPedidoPorId(1);

        assertEquals(1, resultado.getIdPedido());
        assertEquals(5500L, resultado.getPrecioTotal());
        assertEquals(2, resultado.getDetalles().size());
    }

    @Test
    void buscarPedidoInexistenteDebeLanzarNotFound() {

        when(pedidoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.buscarPedidoPorId(99));
    }

    // =============================================
    // CREACION DE PEDIDOS
    // =============================================

    @Test
    void crearPedidoValidoDebeCalcularPreciosOficiales() {

        simularClienteActivo();

        simularMenuDisponible(List.of(
                crearProteina(), crearAcompanamiento()));

        simularGuardado();

        PedidoResponse resultado = pedidoService.crearPedido(crearPedidoRequest());

        assertEquals(10, resultado.getIdPedido());
        assertEquals(5500L, resultado.getPrecioTotal());
        assertEquals("RECIBIDO", resultado.getEstado());
        assertEquals(2, resultado.getDetalles().size());
        assertEquals(ID_MENU, resultado.getIdMenu());
        assertEquals(FECHA_MENU, resultado.getFechaMenu());
        assertFalse(resultado.isPedidoMasivo());

        assertEquals(101,
                resultado.getDetalles().get(0).getIdMenuDetalle());

        assertEquals(4000,
                resultado.getDetalles().get(0).getPrecioUnitario());

        assertEquals(4000L,
                resultado.getDetalles().get(0).getSubtotal());

        verify(pedidoRepository)
                .saveAndFlush(any(Pedido.class));
    }

    @ParameterizedTest
    @CsvSource({
            "1, false",
            "5, false",
            "6, true",
            "10, true"
    })
    void crearPedidoDebeCalcularCantidadYPedidoMasivo(
            int cantidad, boolean masivo) {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, cantidad)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));
        simularGuardado();

        PedidoResponse resultado = pedidoService.crearPedido(request);

        assertEquals(4000L * cantidad,
                resultado.getPrecioTotal());

        assertEquals(masivo, resultado.isPedidoMasivo());

        assertEquals(cantidad,
                resultado.getDetalles().get(0).getCantidad());
    }

    @Test
    void crearPedidoMasivoDebeSumarTodasLasPorciones() {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, 3),
                new PedidoDetalleRequest(106, 3)));

        simularClienteActivo();

        simularMenuDisponible(List.of(
                crearProteina(), crearAcompanamiento()));

        simularGuardado();

        PedidoResponse resultado = pedidoService.crearPedido(request);

        assertTrue(resultado.isPedidoMasivo());
        assertEquals(16500L, resultado.getPrecioTotal());
    }

    @Test
    void crearPedidoConClienteInexistenteDebeRechazar() {

        when(clienteRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verifyNoInteractions(menuClient);
        verificarSinGuardado();
    }

    @Test
    void crearPedidoConClienteInactivoDebeRechazar() {

        clienteActivo.setActivo(false);

        simularClienteActivo();

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verifyNoInteractions(menuClient);
        verificarSinGuardado();
    }

    // =============================================
    // VALIDACIONES GENERALES
    // =============================================

    @Test
    void crearPedidoNuloDebeRechazar() {

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(null));

        verifyNoInteractions(
                clienteRepository, pedidoRepository, menuClient);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "CLIENTE_NULO",
            "CLIENTE_INVALIDO",
            "MENU_NULO",
            "MENU_INVALIDO",
            "COMBINACION_NULA",
            "COMBINACION_INVALIDA",
            "FECHA_NULA",
            "FECHA_PASADA",
            "HORA_NULA",
            "DETALLES_NULOS",
            "DETALLES_VACIOS"
    })
    void crearPedidoConDatosInvalidosDebeRechazar(String caso) {

        PedidoRequest request = crearPedidoRequest();

        switch (caso) {
            case "CLIENTE_NULO" -> request.setIdCliente(null);
            case "CLIENTE_INVALIDO" -> request.setIdCliente(0);
            case "MENU_NULO" -> request.setIdMenu(null);
            case "MENU_INVALIDO" -> request.setIdMenu(-1);
            case "COMBINACION_NULA" ->
                request.setTipoCombinacion(null);
            case "COMBINACION_INVALIDA" ->
                request.setTipoCombinacion("INVALIDO");
            case "FECHA_NULA" -> request.setFechaMenu(null);
            case "FECHA_PASADA" ->
                request.setFechaMenu(FECHA_MENU.minusDays(1));
            case "HORA_NULA" -> request.setHoraRetiro(null);
            case "DETALLES_NULOS" -> request.setDetalles(null);
            case "DETALLES_VACIOS" -> request.setDetalles(List.of());
            default -> throw new IllegalArgumentException(caso);
        }

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verifyNoInteractions(
                clienteRepository, pedidoRepository, menuClient);
    }

    // =============================================
    // VALIDACIONES DE HORARIO
    // =============================================

    @ParameterizedTest
    @ValueSource(strings = {
            "08:59",
            "15:01",
            "16:30"
    })
    void crearPedidoFueraDeHorarioDebeRechazar(String hora) {

        PedidoRequest request = crearPedidoRequest();
        request.setHoraRetiro(LocalTime.parse(hora));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verifyNoInteractions(
                clienteRepository, pedidoRepository, menuClient);
    }

    @ParameterizedTest
    @ValueSource(strings = { "09:30", "10:00" })
    void crearPedidoConHoraPasadaOActualDebeRechazar(
            String hora) {

        PedidoRequest request = crearPedidoRequest();
        request.setHoraRetiro(LocalTime.parse(hora));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verifyNoInteractions(
                clienteRepository, pedidoRepository, menuClient);
    }

    @ParameterizedTest
    @ValueSource(strings = { "09:00", "15:00" })
    void crearPedidoEnLimitesDeHorarioDebePermitir(
            String hora) {

        configurarHora(LocalTime.of(8, 0));

        PedidoRequest request = crearPedidoRequest();
        request.setHoraRetiro(LocalTime.parse(hora));

        simularClienteActivo();

        simularMenuDisponible(List.of(
                crearProteina(), crearAcompanamiento()));

        simularGuardado();

        PedidoResponse resultado = pedidoService.crearPedido(request);

        assertEquals(LocalTime.parse(hora),
                resultado.getHoraRetiro());
    }

    @Test
    void crearPedidoParaJornadaFuturaDebePermitir() {

        LocalDate fechaFutura = FECHA_MENU.plusDays(1);

        PedidoRequest request = crearPedidoRequest();
        request.setFechaMenu(fechaFutura);

        MenuDiarioDto menu = crearMenuPublicado();
        menu.setFechaMenu(fechaFutura);

        MenuDetalleDto proteina = crearProteina();
        proteina.setFechaMenu(fechaFutura);

        MenuDetalleDto arroz = crearAcompanamiento();
        arroz.setFechaMenu(fechaFutura);

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(fechaFutura))
                .thenReturn(menu);

        when(menuClient.obtenerDetallesDisponibles(ID_MENU))
                .thenReturn(List.of(proteina, arroz));

        simularGuardado();

        PedidoResponse resultado = pedidoService.crearPedido(request);

        assertEquals(fechaFutura, resultado.getFechaMenu());
    }

    // =============================================
    // COMUNICACION CON MS-MENU
    // =============================================

    @Test
    void crearPedidoSinMenuPublicadoDebeRechazar() {

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenThrow(new BusinessException(
                        "No existe un menú publicado"));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();

        verify(menuClient, never())
                .obtenerDetallesDisponibles(any(Integer.class));
    }

    @Test
    void crearPedidoConServicioExternoCaidoDebeRechazar() {

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenThrow(new ServicioExternoException(
                        "No fue posible consultar el menú diario"));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConErrorAlConsultarDetallesDebeRechazar() {

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenReturn(crearMenuPublicado());

        when(menuClient.obtenerDetallesDisponibles(ID_MENU))
                .thenThrow(new ServicioExternoException(
                        "No fue posible consultar los platos"));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConMenuNuloDebeRechazar() {

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenReturn(null);

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ID_NULO",
            "FECHA_DISTINTA",
            "ESTADO_INVALIDO"
    })
    void crearPedidoConMenuInconsistenteDebeRechazar(
            String caso) {

        MenuDiarioDto menu = crearMenuPublicado();

        switch (caso) {
            case "ID_NULO" -> menu.setIdMenu(null);
            case "FECHA_DISTINTA" ->
                menu.setFechaMenu(FECHA_MENU.plusDays(1));
            case "ESTADO_INVALIDO" ->
                menu.setEstado("CERRADO");
            default -> throw new IllegalArgumentException(caso);
        }

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenReturn(menu);

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConMenuDeOtroIdDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();
        request.setIdMenu(99);

        simularClienteActivo();

        when(menuClient.obtenerMenuPublicado(FECHA_MENU))
                .thenReturn(crearMenuPublicado());

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    // =============================================
    // VALIDACIONES DE DETALLES
    // =============================================

    @Test
    void crearPedidoConPlatoNoIncluidoEnMenuDebeRechazar() {

        simularClienteActivo();

        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConPlatoNoDisponibleDebeRechazar() {

        MenuDetalleDto proteina = crearProteina();
        proteina.setDisponible(false);

        simularClienteActivo();

        simularMenuDisponible(List.of(
                proteina, crearAcompanamiento()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConMenuSinDetallesDebeRechazar() {

        simularClienteActivo();
        simularMenuDisponible(List.of());

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConDetallesDuplicadosDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, 1),
                new PedidoDetalleRequest(101, 2)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -10 })
    void crearPedidoConCantidadInvalidaDebeRechazar(
            int cantidad) {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, cantidad)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConCantidadNulaDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, null)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1 })
    void crearPedidoConIdentificadorDetalleInvalidoDebeRechazar(
            int idMenuDetalle) {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(idMenuDetalle, 1)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConIdentificadorDetalleNuloDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(null, 1)));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConDetalleNuloDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(
                java.util.Collections.singletonList(null));

        simularClienteActivo();
        simularMenuDisponible(List.of(crearProteina()));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConRespuestaExternaDuplicadaDebeRechazar() {

        MenuDetalleDto proteina = crearProteina();

        simularClienteActivo();

        simularMenuDisponible(List.of(proteina, proteina));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConDetalleExternoNuloDebeRechazar() {

        simularClienteActivo();

        simularMenuDisponible(
                java.util.Collections.singletonList(null));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConIdDetalleExternoNuloDebeRechazar() {

        MenuDetalleDto detalle = crearProteina();
        detalle.setIdMenuDetalle(null);

        simularClienteActivo();
        simularMenuDisponible(List.of(detalle));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "MENU_DISTINTO",
            "FECHA_DISTINTA",
            "PLATO_NULO",
            "PLATO_INVALIDO",
            "NOMBRE_NULO",
            "NOMBRE_VACIO",
            "NOMBRE_LARGO",
            "CATEGORIA_NULA",
            "CATEGORIA_VACIA",
            "CATEGORIA_LARGA",
            "PRECIO_NULO",
            "PRECIO_NEGATIVO"
    })
    void crearPedidoConDetalleExternoInconsistenteDebeRechazar(
            String caso) {

        MenuDetalleDto detalle = crearProteina();

        switch (caso) {
            case "MENU_DISTINTO" -> detalle.setIdMenu(99);
            case "FECHA_DISTINTA" ->
                detalle.setFechaMenu(FECHA_MENU.plusDays(1));
            case "PLATO_NULO" -> detalle.setIdPlato(null);
            case "PLATO_INVALIDO" -> detalle.setIdPlato(0);
            case "NOMBRE_NULO" -> detalle.setNombrePlato(null);
            case "NOMBRE_VACIO" -> detalle.setNombrePlato("   ");
            case "NOMBRE_LARGO" ->
                detalle.setNombrePlato("A".repeat(101));
            case "CATEGORIA_NULA" ->
                detalle.setCodigoCategoria(null);
            case "CATEGORIA_VACIA" ->
                detalle.setCodigoCategoria(" ");
            case "CATEGORIA_LARGA" ->
                detalle.setCodigoCategoria("A".repeat(31));
            case "PRECIO_NULO" -> detalle.setPrecioMenu(null);
            case "PRECIO_NEGATIVO" -> detalle.setPrecioMenu(-100);
            default -> throw new IllegalArgumentException(caso);
        }

        simularClienteActivo();

        simularMenuDisponible(List.of(
                detalle, crearAcompanamiento()));

        assertThrows(ServicioExternoException.class,
                () -> pedidoService.crearPedido(crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void crearPedidoConTotalDesbordadoDebeRechazar() {

        int maximo = Integer.MAX_VALUE;

        PedidoRequest request = crearPedidoRequest();

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, maximo),
                new PedidoDetalleRequest(106, maximo),
                new PedidoDetalleRequest(110, maximo)));

        MenuDetalleDto primero = crearProteina();
        primero.setPrecioMenu(maximo);

        MenuDetalleDto segundo = crearAcompanamiento();
        segundo.setPrecioMenu(maximo);

        MenuDetalleDto tercero = crearDetalleMenu(
                110, 10, "Leche Asada", "POSTRE", maximo);

        simularClienteActivo();

        simularMenuDisponible(List.of(
                primero, segundo, tercero));

        assertThrows(BusinessException.class,
                () -> pedidoService.crearPedido(request));

        verificarSinGuardado();
    }

    // =============================================
    // ACTUALIZACION DE PEDIDOS
    // =============================================

    @Test
    void actualizarPedidoDebeRecalcularYConservarDetallesExistentes() {

        Pedido existente = crearPedidoEntidad(1, "RECIBIDO");

        PedidoDetalle detalleOriginal = existente.getDetalles().get(0);

        PedidoRequest request = crearPedidoRequest();

        request.setHoraRetiro(LocalTime.of(14, 0));
        request.setObservaciones("Sin sal ni azúcar");

        request.setDetalles(List.of(
                new PedidoDetalleRequest(101, 2),
                new PedidoDetalleRequest(110, 1)));

        MenuDetalleDto proteina = crearProteina();
        proteina.setPrecioMenu(4500);

        MenuDetalleDto postre = crearDetalleMenu(
                110, 10, "Leche Asada", "POSTRE", 1500);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(existente));

        simularClienteActivo();

        simularMenuDisponible(List.of(proteina, postre));

        simularGuardado();

        PedidoResponse resultado = pedidoService.actualizarPedido(1, request);

        assertEquals(10500L, resultado.getPrecioTotal());
        assertEquals(LocalTime.of(14, 0), resultado.getHoraRetiro());
        assertEquals("Sin sal ni azúcar", resultado.getObservaciones());
        assertEquals("RECIBIDO", resultado.getEstado());
        assertEquals(2, resultado.getDetalles().size());

        // Conserva la entidad del plato que permanece seleccionado.
        assertSame(detalleOriginal,
                existente.getDetalles().get(0));

        assertEquals(1, detalleOriginal.getIdPedidoDetalle());
        assertEquals(2, detalleOriginal.getCantidad());
        assertEquals(4500, detalleOriginal.getPrecioUnitario());

        assertFalse(existente.getDetalles().stream()
                .anyMatch(d -> d.getIdMenuDetalle().equals(106)));

        assertTrue(existente.getDetalles().stream()
                .anyMatch(d -> d.getIdMenuDetalle().equals(110)));

        assertEquals(Instant.now(clock),
                existente.getFechaActualizacion());

        verify(pedidoRepository).saveAndFlush(existente);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "EN_PREPARACION",
            "LISTO",
            "ENTREGADO",
            "CANCELADO"
    })
    void actualizarPedidoConEstadoNoPermitidoDebeRechazar(
            String estado) {

        Pedido pedido = crearPedidoEntidad(1, estado);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(
                        1, crearPedidoRequest()));

        verifyNoInteractions(menuClient);
        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(strings = { "12:00", "12:01", "13:30" })
    void actualizarPedidoDesdeMediodiaDebeRechazar(
            String hora) {

        configurarHora(LocalTime.parse(hora));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(
                        1, crearPedidoRequest()));

        verifyNoInteractions(menuClient);
        verificarSinGuardado();
    }

    @Test
    void actualizarPedidoAntesDeMediodiaDebePermitir() {

        configurarHora(LocalTime.of(11, 59));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        simularClienteActivo();

        simularMenuDisponible(List.of(
                crearProteina(), crearAcompanamiento()));

        simularGuardado();

        PedidoResponse resultado = pedidoService.actualizarPedido(
                1, crearPedidoRequest());

        assertEquals("RECIBIDO", resultado.getEstado());
        assertEquals(5500L, resultado.getPrecioTotal());
    }

    @Test
    void actualizarPedidoDeJornadaAnteriorDebeRechazar() {

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        pedido.setFechaMenu(FECHA_MENU.minusDays(1));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(
                        1, crearPedidoRequest()));

        verificarSinGuardado();
    }

    @Test
    void actualizarPedidoCambiandoClienteDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();
        request.setIdCliente(2);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(1, request));

        verifyNoInteractions(menuClient, clienteRepository);
        verificarSinGuardado();
    }

    @Test
    void actualizarPedidoCambiandoMenuDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();
        request.setIdMenu(99);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(1, request));

        verificarSinGuardado();
    }

    @Test
    void actualizarPedidoCambiandoJornadaDebeRechazar() {

        PedidoRequest request = crearPedidoRequest();

        request.setFechaMenu(FECHA_MENU.plusDays(1));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(1, request));

        verificarSinGuardado();
    }

    @Test
    void actualizarPedidoInexistenteDebeLanzarNotFound() {

        when(pedidoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.actualizarPedido(
                        99, crearPedidoRequest()));

        verificarSinGuardado();
    }

    // =============================================
    // TRANSICIONES DE ESTADOS
    // =============================================

    @ParameterizedTest
    @CsvSource({
            "RECIBIDO, EN_PREPARACION",
            "EN_PREPARACION, LISTO",
            "LISTO, ENTREGADO"
    })
    void cambiarEstadoPedidoDebePermitirTransicionValida(
            String estadoActual, String estadoNuevo) {

        Pedido pedido = crearPedidoEntidad(1, estadoActual);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cambiarEstadoPedido(1, estadoNuevo);

        assertEquals(estadoNuevo, resultado.getEstado());

        verify(pedidoRepository).saveAndFlush(pedido);
    }

    @ParameterizedTest
    @CsvSource({
            "RECIBIDO, LISTO",
            "RECIBIDO, ENTREGADO",
            "RECIBIDO, RECIBIDO",
            "EN_PREPARACION, RECIBIDO",
            "EN_PREPARACION, ENTREGADO",
            "LISTO, RECIBIDO",
            "LISTO, EN_PREPARACION",
            "ENTREGADO, RECIBIDO",
            "ENTREGADO, LISTO",
            "CANCELADO, RECIBIDO"
    })
    void cambiarEstadoPedidoDebeRechazarTransicionInvalida(
            String estadoActual, String estadoNuevo) {

        Pedido pedido = crearPedidoEntidad(1, estadoActual);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.cambiarEstadoPedido(
                        1, estadoNuevo));

        assertEquals(estadoActual, pedido.getEstado());

        verificarSinGuardado();
    }

    @Test
    void cambiarEstadoPedidoDebeNormalizarEstado() {

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cambiarEstadoPedido(
                1, " en_preparacion ");

        assertEquals("EN_PREPARACION", resultado.getEstado());
    }

    @Test
    void cambiarEstadoPedidoConEstadoDesconocidoDebeRechazar() {

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.cambiarEstadoPedido(
                        1, "PENDIENTE"));

        verificarSinGuardado();
    }

    @Test
    void cambiarEstadoPedidoInexistenteDebeLanzarNotFound() {

        when(pedidoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.cambiarEstadoPedido(
                        99, "EN_PREPARACION"));

        verificarSinGuardado();
    }

    // =============================================
    // CANCELACION DE PEDIDOS
    // =============================================

    @Test
    void cancelarPedidoRecibidoDebeConservarHistorial() {

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cancelarPedido(1);

        assertEquals("CANCELADO", resultado.getEstado());
        assertEquals(5500L, resultado.getPrecioTotal());
        assertEquals(2, resultado.getDetalles().size());

        verify(pedidoRepository).saveAndFlush(pedido);

        verify(pedidoRepository, never())
                .delete(any(Pedido.class));
    }

    @Test
    void cambiarEstadoACanceladoDebeAplicarCancelacion() {

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cambiarEstadoPedido(1, "CANCELADO");

        assertEquals("CANCELADO", resultado.getEstado());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "EN_PREPARACION",
            "LISTO",
            "ENTREGADO",
            "CANCELADO"
    })
    void cancelarPedidoConEstadoNoPermitidoDebeRechazar(
            String estado) {

        Pedido pedido = crearPedidoEntidad(1, estado);

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.cancelarPedido(1));

        assertEquals(estado, pedido.getEstado());

        verificarSinGuardado();
    }

    @ParameterizedTest
    @ValueSource(strings = { "12:00", "13:00", "15:00" })
    void cancelarPedidoDesdeMediodiaDebeRechazar(
            String hora) {

        configurarHora(LocalTime.parse(hora));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        assertThrows(BusinessException.class,
                () -> pedidoService.cancelarPedido(1));

        verificarSinGuardado();
    }

    @Test
    void cancelarPedidoAntesDeMediodiaDebePermitir() {

        configurarHora(LocalTime.of(11, 59));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(
                        crearPedidoEntidad(1, "RECIBIDO")));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cancelarPedido(1);

        assertEquals("CANCELADO", resultado.getEstado());
    }

    @Test
    void cancelarPedidoDeJornadaFuturaDebePermitir() {

        configurarHora(LocalTime.of(16, 0));

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        pedido.setFechaMenu(FECHA_MENU.plusDays(1));

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        simularGuardado();

        PedidoResponse resultado = pedidoService.cancelarPedido(1);

        assertEquals("CANCELADO", resultado.getEstado());
    }

    @Test
    void cancelarPedidoInexistenteDebeLanzarNotFound() {

        when(pedidoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.cancelarPedido(99));

        verificarSinGuardado();
    }

    // =============================================
    // ELIMINACION LOGICA
    // =============================================

    @Test
    void eliminarPedidoDebeCancelarSinEliminarFisicamente() {

        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        pedidoService.eliminarPedido(1);

        assertEquals("CANCELADO", pedido.getEstado());
        assertEquals(2, pedido.getDetalles().size());

        verify(pedidoRepository).saveAndFlush(pedido);

        verify(pedidoRepository, never())
                .delete(any(Pedido.class));
    }

    @Test
    void eliminarPedidoEntregadoDebeRechazar() {

        Pedido pedido = crearPedidoEntidad(1, "ENTREGADO");

        when(pedidoRepository.findById(1))
                .thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.eliminarPedido(1));

        assertEquals("ENTREGADO", pedido.getEstado());

        verificarSinGuardado();

        verify(pedidoRepository, never())
                .delete(any(Pedido.class));
    }

    @Test
    void eliminarPedidoInexistenteDebeLanzarNotFound() {

        when(pedidoRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> pedidoService.eliminarPedido(99));

        verificarSinGuardado();
    }

}