package com.casajojo.pedido.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final Set<String> COMBINACIONES_VALIDAS = Set.of(
            "ESTANDAR",
            "DOBLE_PROTEINA",
            "DOBLE_ACOMPANAMIENTO",
            "SOLO_ENSALADA");

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "RECIBIDO",
            "EN_PREPARACION",
            "LISTO",
            "ENTREGADO",
            "CANCELADO");

    private static final List<String> ESTADOS_OPERATIVOS = List.of(
            "RECIBIDO",
            "EN_PREPARACION",
            "LISTO");

    private static final Map<String, String> TRANSICIONES_VALIDAS = Map.of(
            "RECIBIDO", "EN_PREPARACION",
            "EN_PREPARACION", "LISTO",
            "LISTO", "ENTREGADO");

    private static final LocalTime HORA_INICIO_RETIRO = LocalTime.of(9, 0);

    private static final LocalTime HORA_FIN_RETIRO = LocalTime.of(15, 0);

    private static final LocalTime HORA_LIMITE_MODIFICACION = LocalTime.of(12, 0);

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoMapper pedidoMapper;
    private final PedidoDetalleMapper pedidoDetalleMapper;
    private final MenuClient menuClient;
    private final Clock clock;

    // =============================================
    // CONSULTAS DE PEDIDOS
    // =============================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {

        return pedidoRepository
                .findAllByOrderByFechaMenuDescHoraRetiroAsc()
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorEstado(String estado) {

        String estadoValidado = validarEstado(estado);

        return pedidoRepository
                .findByEstadoOrderByFechaMenuDescHoraRetiroAsc(
                        estadoValidado)
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorCliente(
            Integer idCliente) {

        if (!clienteRepository.existsById(idCliente)) {
            throw new ResourceNotFoundException(
                    "No se encontró el cliente con ID " + idCliente);
        }

        return pedidoRepository
                .findByCliente_IdClienteOrderByFechaCreacionDesc(
                        idCliente)
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorJornada(
            LocalDate fechaMenu) {

        validarFechaConsulta(fechaMenu);

        return pedidoRepository
                .findByFechaMenuOrderByHoraRetiroAsc(fechaMenu)
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorJornadaYEstado(
            LocalDate fechaMenu, String estado) {

        validarFechaConsulta(fechaMenu);

        String estadoValidado = validarEstado(estado);

        return pedidoRepository
                .findByFechaMenuAndEstadoOrderByHoraRetiroAsc(
                        fechaMenu, estadoValidado)
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    // Lista los pedidos pendientes de caja y cocina.
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosOperativos(
            LocalDate fechaMenu) {

        LocalDate jornada = fechaMenu != null
                ? fechaMenu
                : LocalDate.now(clock);

        return pedidoRepository
                .findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
                        jornada, ESTADOS_OPERATIVOS)
                .stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPedidoPorId(Integer idPedido) {

        Pedido pedido = obtenerPedidoEntidad(idPedido);

        return pedidoMapper.toResponse(pedido);
    }

    // =============================================
    // CREACION DE PEDIDOS
    // =============================================

    @Transactional
    public PedidoResponse crearPedido(PedidoRequest request) {

        validarReglasPedido(request);

        Cliente cliente = obtenerClienteActivo(
                request.getIdCliente());

        // Consulta y valida los platos mediante ms-menu.
        List<DetalleValidado> detallesValidados = validarMenuYDetalles(request);

        long precioTotal = calcularTotal(detallesValidados);

        Pedido pedido = pedidoMapper.toEntity(
                request, cliente, precioTotal);

        for (DetalleValidado item : detallesValidados) {

            PedidoDetalle detalle = crearDetalle(item, pedido);

            pedido.getDetalles().add(detalle);
        }

        return pedidoMapper.toResponse(
                pedidoRepository.saveAndFlush(pedido));
    }

    // =============================================
    // MODIFICACION DE PEDIDOS
    // =============================================

    @Transactional
    public PedidoResponse actualizarPedido(
            Integer idPedido, PedidoRequest request) {

        Pedido pedido = obtenerPedidoEntidad(idPedido);

        validarPedidoModificable(pedido);
        validarReglasPedido(request);

        // Impide cambiar el propietario del pedido.
        if (!Objects.equals(
                pedido.getCliente().getIdCliente(),
                request.getIdCliente())) {

            throw new BusinessException(
                    "No se puede cambiar el cliente asociado al pedido");
        }

        // Impide trasladar un pedido a otro menu o jornada.
        if (!Objects.equals(pedido.getIdMenu(), request.getIdMenu())
                || !Objects.equals(
                        pedido.getFechaMenu(),
                        request.getFechaMenu())) {

            throw new BusinessException(
                    "No se puede cambiar el menú ni la jornada del pedido");
        }

        obtenerClienteActivo(request.getIdCliente());

        List<DetalleValidado> detallesValidados = validarMenuYDetalles(request);

        long precioTotal = calcularTotal(detallesValidados);

        pedidoMapper.updateEntity(
                request, pedido, precioTotal);

        actualizarDetalles(pedido, detallesValidados);

        // Garantiza una modificacion de la entidad principal.
        pedido.setFechaActualizacion(Instant.now(clock));

        return pedidoMapper.toResponse(
                pedidoRepository.saveAndFlush(pedido));
    }

    // =============================================
    // CAMBIOS DE ESTADO
    // =============================================

    @Transactional
    public PedidoResponse cambiarEstadoPedido(
            Integer idPedido, String nuevoEstado) {

        Pedido pedido = obtenerPedidoEntidad(idPedido);

        String estadoValidado = validarEstado(nuevoEstado);

        if ("CANCELADO".equals(estadoValidado)) {
            aplicarCancelacion(pedido);

            return pedidoMapper.toResponse(
                    pedidoRepository.saveAndFlush(pedido));
        }

        String estadoSiguiente = TRANSICIONES_VALIDAS.get(pedido.getEstado());

        if (!estadoValidado.equals(estadoSiguiente)) {

            throw new BusinessException(
                    "No se puede cambiar el pedido de "
                            + pedido.getEstado()
                            + " a "
                            + estadoValidado);
        }

        pedido.setEstado(estadoValidado);

        return pedidoMapper.toResponse(
                pedidoRepository.saveAndFlush(pedido));
    }

    // Cancela un pedido conservando su informacion.
    @Transactional
    public PedidoResponse cancelarPedido(Integer idPedido) {

        Pedido pedido = obtenerPedidoEntidad(idPedido);

        aplicarCancelacion(pedido);

        return pedidoMapper.toResponse(
                pedidoRepository.saveAndFlush(pedido));
    }

    // Mantiene la compatibilidad con el endpoint DELETE.
    // La eliminacion ahora es logica.
    @Transactional
    public void eliminarPedido(Integer idPedido) {

        Pedido pedido = obtenerPedidoEntidad(idPedido);

        aplicarCancelacion(pedido);

        pedidoRepository.saveAndFlush(pedido);
    }

    // =============================================
    // VALIDACIONES DE ENTIDADES
    // =============================================

    private Pedido obtenerPedidoEntidad(Integer idPedido) {

        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el pedido con ID " + idPedido));
    }

    private Cliente obtenerClienteActivo(Integer idCliente) {

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el cliente con ID " + idCliente));

        if (!cliente.isActivo()) {
            throw new BusinessException(
                    "El cliente se encuentra inactivo");
        }

        return cliente;
    }

    private void validarFechaConsulta(LocalDate fechaMenu) {

        if (fechaMenu == null) {
            throw new BusinessException(
                    "La fecha del menú es obligatoria");
        }
    }

    private String validarEstado(String estado) {

        if (estado == null || estado.isBlank()) {
            throw new BusinessException(
                    "El estado del pedido es obligatorio");
        }

        String estadoNormalizado = estado.trim().toUpperCase(Locale.ROOT);

        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new BusinessException(
                    "El estado del pedido no es válido");
        }

        return estadoNormalizado;
    }

    // =============================================
    // VALIDACIONES DE NEGOCIO
    // =============================================

    private void validarReglasPedido(PedidoRequest request) {

        if (request == null) {
            throw new BusinessException(
                    "Los datos del pedido son obligatorios");
        }

        if (request.getIdCliente() == null
                || request.getIdCliente() <= 0) {

            throw new BusinessException(
                    "El identificador del cliente no es válido");
        }

        if (request.getIdMenu() == null
                || request.getIdMenu() <= 0) {

            throw new BusinessException(
                    "El identificador del menú no es válido");
        }

        if (request.getTipoCombinacion() == null
                || !COMBINACIONES_VALIDAS.contains(
                        request.getTipoCombinacion())) {

            throw new BusinessException(
                    "El tipo de combinación no es válido");
        }

        if (request.getFechaMenu() == null) {
            throw new BusinessException(
                    "La fecha del menú es obligatoria");
        }

        ZonedDateTime ahora = ZonedDateTime.now(clock);

        if (request.getFechaMenu().isBefore(ahora.toLocalDate())) {
            throw new BusinessException(
                    "No se pueden registrar pedidos para fechas pasadas");
        }

        LocalTime horaRetiro = request.getHoraRetiro();

        if (horaRetiro == null) {
            throw new BusinessException(
                    "La hora de retiro es obligatoria");
        }

        if (horaRetiro.isBefore(HORA_INICIO_RETIRO)
                || horaRetiro.isAfter(HORA_FIN_RETIRO)) {

            throw new BusinessException(
                    "La hora de retiro debe estar entre las 09:00 y las 15:00 hrs");
        }

        // Impide seleccionar una hora de retiro que ya paso.
        if (request.getFechaMenu().equals(ahora.toLocalDate())
                && !horaRetiro.isAfter(ahora.toLocalTime())) {

            throw new BusinessException(
                    "La hora de retiro debe ser posterior a la hora actual");
        }

        if (request.getDetalles() == null
                || request.getDetalles().isEmpty()) {

            throw new BusinessException(
                    "El pedido debe incluir al menos un plato");
        }
    }

    // Solo permite modificar pedidos recibidos antes del limite.
    private void validarPedidoModificable(Pedido pedido) {

        if (!"RECIBIDO".equals(pedido.getEstado())) {
            throw new BusinessException(
                    "Solo se pueden modificar o cancelar pedidos recibidos");
        }

        ZonedDateTime ahora = ZonedDateTime.now(clock);

        if (pedido.getFechaMenu().isBefore(ahora.toLocalDate())) {
            throw new BusinessException(
                    "No se pueden modificar pedidos de jornadas anteriores");
        }

        if (pedido.getFechaMenu().equals(ahora.toLocalDate())
                && !ahora.toLocalTime()
                        .isBefore(HORA_LIMITE_MODIFICACION)) {

            throw new BusinessException(
                    "Los pedidos solo se pueden modificar o cancelar antes de las 12:00 hrs");
        }
    }

    private void aplicarCancelacion(Pedido pedido) {

        validarPedidoModificable(pedido);

        pedido.setEstado("CANCELADO");
    }

    // =============================================
    // COMUNICACION CON MS-MENU
    // =============================================

    private List<DetalleValidado> validarMenuYDetalles(
            PedidoRequest request) {

        // Comprueba que existe un menu publicado.
        MenuDiarioDto menu = menuClient.obtenerMenuPublicado(
                request.getFechaMenu());

        if (menu == null
                || menu.getIdMenu() == null
                || !Objects.equals(
                        menu.getFechaMenu(), request.getFechaMenu())
                || !"PUBLICADO".equals(menu.getEstado())) {

            throw new ServicioExternoException(
                    "ms-menu devolvió información inconsistente del menú");
        }

        if (!Objects.equals(menu.getIdMenu(), request.getIdMenu())) {
            throw new BusinessException(
                    "El menú seleccionado no corresponde a la jornada indicada");
        }

        // Obtiene los platos disponibles y sus precios oficiales.
        List<MenuDetalleDto> disponibles = menuClient.obtenerDetallesDisponibles(menu.getIdMenu());

        Map<Integer, MenuDetalleDto> detallesMenu = new HashMap<>();

        for (MenuDetalleDto item : disponibles) {

            if (item == null || item.getIdMenuDetalle() == null) {
                throw new ServicioExternoException(
                        "ms-menu devolvió un detalle inválido");
            }

            if (detallesMenu.putIfAbsent(
                    item.getIdMenuDetalle(), item) != null) {

                throw new ServicioExternoException(
                        "ms-menu devolvió detalles duplicados");
            }
        }

        List<DetalleValidado> resultado = new ArrayList<>();

        Set<Integer> identificadores = new HashSet<>();

        for (PedidoDetalleRequest item : request.getDetalles()) {

            if (item == null
                    || item.getIdMenuDetalle() == null
                    || item.getIdMenuDetalle() <= 0
                    || item.getCantidad() == null
                    || item.getCantidad() <= 0) {

                throw new BusinessException(
                        "El pedido contiene un detalle inválido");
            }

            // Impide registrar el mismo plato en varias lineas.
            if (!identificadores.add(item.getIdMenuDetalle())) {

                throw new BusinessException(
                        "No se permiten detalles duplicados. Utilice la cantidad");
            }

            MenuDetalleDto detalleMenu = detallesMenu.get(item.getIdMenuDetalle());

            if (detalleMenu == null
                    || !Boolean.TRUE.equals(detalleMenu.getDisponible())) {

                throw new BusinessException(
                        "El plato seleccionado no está disponible en el menú");
            }

            validarDatosDetalleMenu(detalleMenu, request);

            resultado.add(new DetalleValidado(item, detalleMenu));
        }

        return resultado;
    }

    // Valida la informacion recibida desde el servicio externo.
    private void validarDatosDetalleMenu(
            MenuDetalleDto detalle, PedidoRequest request) {

        if (!Objects.equals(
                detalle.getIdMenu(), request.getIdMenu())
                || !Objects.equals(
                        detalle.getFechaMenu(), request.getFechaMenu())
                || detalle.getIdPlato() == null
                || detalle.getIdPlato() <= 0
                || detalle.getNombrePlato() == null
                || detalle.getNombrePlato().isBlank()
                || detalle.getNombrePlato().length() > 100
                || detalle.getCodigoCategoria() == null
                || detalle.getCodigoCategoria().isBlank()
                || detalle.getCodigoCategoria().length() > 30
                || detalle.getPrecioMenu() == null
                || detalle.getPrecioMenu() < 0) {

            throw new ServicioExternoException(
                    "ms-menu devolvió información inválida de un plato");
        }
    }

    // =============================================
    // GESTION DE DETALLES Y PRECIOS
    // =============================================

    private PedidoDetalle crearDetalle(
            DetalleValidado item, Pedido pedido) {

        MenuDetalleDto menu = item.menuDetalle();

        return pedidoDetalleMapper.toEntity(
                item.request(),
                pedido,
                menu.getIdPlato(),
                menu.getNombrePlato(),
                menu.getCodigoCategoria(),
                menu.getPrecioMenu());
    }

    // Actualiza los detalles sin duplicar registros existentes.
    private void actualizarDetalles(
            Pedido pedido, List<DetalleValidado> detallesValidados) {

        Map<Integer, PedidoDetalle> existentes = new HashMap<>();

        for (PedidoDetalle detalle : pedido.getDetalles()) {
            existentes.put(detalle.getIdMenuDetalle(), detalle);
        }

        Set<Integer> seleccionados = new HashSet<>();

        for (DetalleValidado item : detallesValidados) {

            Integer idMenuDetalle = item.request().getIdMenuDetalle();

            seleccionados.add(idMenuDetalle);

            PedidoDetalle existente = existentes.get(idMenuDetalle);

            if (existente == null) {

                pedido.getDetalles().add(
                        crearDetalle(item, pedido));

            } else {

                MenuDetalleDto menu = item.menuDetalle();

                existente.setIdPlato(menu.getIdPlato());
                existente.setNombrePlato(menu.getNombrePlato());
                existente.setCategoriaPlato(menu.getCodigoCategoria());
                existente.setPrecioUnitario(menu.getPrecioMenu());
                existente.setCantidad(item.request().getCantidad());
            }
        }

        // Elimina solamente los platos retirados de la seleccion.
        pedido.getDetalles().removeIf(detalle -> !seleccionados.contains(detalle.getIdMenuDetalle()));
    }

    // Calcula el total utilizando exclusivamente precios de ms-menu.
    private long calcularTotal(List<DetalleValidado> detalles) {

        long total = 0L;

        try {

            for (DetalleValidado item : detalles) {

                long subtotal = (long) item.menuDetalle().getPrecioMenu()
                        * item.request().getCantidad();

                total = Math.addExact(total, subtotal);
            }

        } catch (ArithmeticException ex) {

            throw new BusinessException(
                    "El monto del pedido supera el máximo permitido");
        }

        return total;
    }

    // Agrupa la solicitud con la informacion oficial del plato.
    private record DetalleValidado(
            PedidoDetalleRequest request,
            MenuDetalleDto menuDetalle) {
    }

}