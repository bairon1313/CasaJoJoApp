package com.casajojo.clientes.service;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.casajojo.clientes.dto.request.PedidoDetalleRequest;
import com.casajojo.clientes.dto.request.PedidoRequest;
import com.casajojo.clientes.dto.response.PedidoResponse;
import com.casajojo.clientes.entity.Cliente;
import com.casajojo.clientes.entity.Pedido;
import com.casajojo.clientes.exception.BusinessException;
import com.casajojo.clientes.exception.ResourceNotFoundException;
import com.casajojo.clientes.mapper.PedidoMapper;
import com.casajojo.clientes.repository.ClienteRepository;
import com.casajojo.clientes.repository.PedidoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final Set<String> COMBINACIONES_VALIDAS = Set.of(
            "ESTANDAR", "DOBLE_PROTEINA", "DOBLE_ACOMPANAMIENTO", "SOLO_ENSALADA");

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "RECIBIDO", "EN_PREPARACION", "LISTO", "ENTREGADO");

    private static final LocalTime HORA_INICIO_RETIRO = LocalTime.of(9, 0);
    private static final LocalTime HORA_FIN_RETIRO = LocalTime.of(15, 0);

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoMapper pedidoMapper;

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {
        return pedidoRepository.findAllByOrderByHoraRetiroAsc().stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorEstado(String estado) {
        String estadoNormalizado = validarEstado(estado);
        return pedidoRepository.findByEstadoOrderByHoraRetiroAsc(estadoNormalizado).stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosPorCliente(Integer idCliente) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new ResourceNotFoundException("No se encontró el cliente con ID " + idCliente);
        }
        return pedidoRepository.findByCliente_IdClienteOrderByFechaCreacionDesc(idCliente).stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPedidoPorId(Integer idPedido) {
        Pedido pedido = obtenerPedidoEntidad(idPedido);
        return pedidoMapper.toResponse(pedido);
    }

    @Transactional
    public PedidoResponse crearPedido(PedidoRequest request) {
        Cliente cliente = obtenerClienteActivo(request.getIdCliente());
        validarReglasPedido(request);

        Integer precioTotal = calcularTotal(request.getDetalles());
        Pedido pedido = pedidoMapper.toEntity(request, cliente, precioTotal);

        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizarPedido(Integer idPedido, PedidoRequest request) {
        Pedido pedido = obtenerPedidoEntidad(idPedido);

        if ("ENTREGADO".equals(pedido.getEstado())) {
            throw new BusinessException("No se puede modificar un pedido que ya fue entregado");
        }

        Cliente cliente = obtenerClienteActivo(request.getIdCliente());
        validarReglasPedido(request);

        Integer precioTotal = calcularTotal(request.getDetalles());
        pedidoMapper.updateEntity(request, pedido, cliente, precioTotal);

        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse cambiarEstadoPedido(Integer idPedido, String nuevoEstado) {
        Pedido pedido = obtenerPedidoEntidad(idPedido);
        String estadoValidado = validarEstado(nuevoEstado);

        pedido.setEstado(estadoValidado);
        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public void eliminarPedido(Integer idPedido) {
        Pedido pedido = obtenerPedidoEntidad(idPedido);

        if ("ENTREGADO".equals(pedido.getEstado())) {
            throw new BusinessException("No se puede eliminar un pedido que ya fue entregado");
        }

        pedidoRepository.delete(pedido);
    }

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
            throw new BusinessException("El cliente con ID " + idCliente + " se encuentra inactivo");
        }
        return cliente;
    }

    private void validarReglasPedido(PedidoRequest request) {
        String combinacion = request.getTipoCombinacion().trim().toUpperCase();
        if (!COMBINACIONES_VALIDAS.contains(combinacion)) {
            throw new BusinessException(
                    "Tipo de combinación inválido. Valores permitidos: " + COMBINACIONES_VALIDAS);
        }

        LocalTime hora = LocalTime.parse(request.getHoraRetiro().trim());
        if (hora.isBefore(HORA_INICIO_RETIRO) || hora.isAfter(HORA_FIN_RETIRO)) {
            throw new BusinessException(
                    "La hora de retiro debe estar entre las 09:00 y las 15:00 hrs");
        }
    }

    private String validarEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new BusinessException("El estado del pedido es obligatorio");
        }
        String estadoNormalizado = estado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new BusinessException(
                    "Estado inválido. Valores permitidos: " + ESTADOS_VALIDOS);
        }
        return estadoNormalizado;
    }

    private Integer calcularTotal(List<PedidoDetalleRequest> detalles) {
        return detalles.stream()
                .mapToInt(d -> d.getPrecioUnitario() * d.getCantidad())
                .sum();
    }

}