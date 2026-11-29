package com.casajojo.pedido.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.casajojo.pedido.dto.request.PedidoRequest;
import com.casajojo.pedido.dto.response.PedidoDetalleResponse;
import com.casajojo.pedido.dto.response.PedidoResponse;
import com.casajojo.pedido.entity.Cliente;
import com.casajojo.pedido.entity.Pedido;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PedidoMapper {

    private final PedidoDetalleMapper pedidoDetalleMapper;

    // Convierte el Request en una nueva entidad Pedido.
    public Pedido toEntity(
            PedidoRequest request,
            Cliente cliente,
            Long precioTotal) {

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setIdMenu(request.getIdMenu());
        pedido.setFechaMenu(request.getFechaMenu());
        pedido.setTipoCombinacion(request.getTipoCombinacion());
        pedido.setPorcionDobleEnsalada(
                Boolean.TRUE.equals(request.getPorcionDobleEnsalada()));
        pedido.setHoraRetiro(request.getHoraRetiro());
        pedido.setObservaciones(
                request.getObservaciones() != null
                        ? request.getObservaciones().trim()
                        : "");
        pedido.setPrecioTotal(precioTotal);
        pedido.setEstado("RECIBIDO");

        return pedido;
    }

    // Convierte una entidad Pedido en un DTO Response.
    public PedidoResponse toResponse(Pedido pedido) {

        PedidoResponse response = new PedidoResponse();

        response.setIdPedido(pedido.getIdPedido());

        // Informacion del cliente.
        Cliente cliente = pedido.getCliente();

        response.setIdCliente(cliente.getIdCliente());
        response.setNombreCliente(cliente.getNombre());
        response.setTelefonoCliente(cliente.getTelefono());

        // Informacion del menu diario.
        response.setIdMenu(pedido.getIdMenu());
        response.setFechaMenu(pedido.getFechaMenu());

        // Informacion general del pedido.
        response.setTipoCombinacion(pedido.getTipoCombinacion());
        response.setPorcionDobleEnsalada(
                pedido.isPorcionDobleEnsalada());
        response.setHoraRetiro(pedido.getHoraRetiro());
        response.setObservaciones(pedido.getObservaciones());
        response.setPrecioTotal(pedido.getPrecioTotal());
        response.setEstado(pedido.getEstado());
        response.setFechaCreacion(pedido.getFechaCreacion());
        response.setFechaActualizacion(
                pedido.getFechaActualizacion());

        // Identifica pedidos superiores a cinco unidades.
        long cantidadTotal = pedido.getDetalles().stream()
                .mapToLong(detalle -> detalle.getCantidad())
                .sum();

        response.setPedidoMasivo(cantidadTotal > 5);

        // Transforma los detalles utilizando su propio mapper.
        List<PedidoDetalleResponse> detallesResponse = pedido.getDetalles().stream()
                .map(pedidoDetalleMapper::toResponse)
                .toList();

        response.setDetalles(detallesResponse);

        return response;
    }

    // Actualiza solamente los datos modificables del pedido.
    public void updateEntity(
            PedidoRequest request,
            Pedido pedido,
            Long precioTotal) {

        pedido.setTipoCombinacion(request.getTipoCombinacion());
        pedido.setPorcionDobleEnsalada(
                Boolean.TRUE.equals(request.getPorcionDobleEnsalada()));
        pedido.setHoraRetiro(request.getHoraRetiro());
        pedido.setObservaciones(
                request.getObservaciones() != null
                        ? request.getObservaciones().trim()
                        : "");
        pedido.setPrecioTotal(precioTotal);
    }

}