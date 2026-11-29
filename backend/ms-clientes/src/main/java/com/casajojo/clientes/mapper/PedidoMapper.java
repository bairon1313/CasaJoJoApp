package com.casajojo.clientes.mapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.casajojo.clientes.dto.request.PedidoDetalleRequest;
import com.casajojo.clientes.dto.request.PedidoRequest;
import com.casajojo.clientes.dto.response.PedidoDetalleResponse;
import com.casajojo.clientes.dto.response.PedidoResponse;
import com.casajojo.clientes.entity.Cliente;
import com.casajojo.clientes.entity.Pedido;
import com.casajojo.clientes.entity.PedidoDetalle;

@Component
public class PedidoMapper {

    public Pedido toEntity(PedidoRequest request, Cliente cliente, Integer precioTotal) {
        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setTipoCombinacion(request.getTipoCombinacion().trim().toUpperCase());
        pedido.setPorcionDobleEnsalada(Boolean.TRUE.equals(request.getPorcionDobleEnsalada()));
        pedido.setHoraRetiro(request.getHoraRetiro().trim());
        pedido.setObservaciones(request.getObservaciones() != null ? request.getObservaciones().trim() : "");
        pedido.setPrecioTotal(precioTotal);
        pedido.setEstado("RECIBIDO");
        pedido.setFechaCreacion(LocalDateTime.now());

        List<PedidoDetalle> detalles = new ArrayList<>();
        for (PedidoDetalleRequest item : request.getDetalles()) {
            detalles.add(toDetalleEntity(item, pedido));
        }
        pedido.setDetalles(detalles);

        return pedido;
    }

    public PedidoDetalle toDetalleEntity(PedidoDetalleRequest item, Pedido pedido) {
        PedidoDetalle detalle = new PedidoDetalle();

        detalle.setPedido(pedido);
        detalle.setIdPlato(item.getIdPlato());
        detalle.setNombrePlato(item.getNombrePlato().trim());
        detalle.setCategoriaPlato(item.getCategoriaPlato().trim().toUpperCase());
        detalle.setPrecioUnitario(item.getPrecioUnitario());
        detalle.setCantidad(item.getCantidad());

        return detalle;
    }

    public PedidoResponse toResponse(Pedido pedido) {
        PedidoResponse response = new PedidoResponse();

        response.setIdPedido(pedido.getIdPedido());

        Cliente cliente = pedido.getCliente();
        response.setIdCliente(cliente.getIdCliente());
        response.setNombreCliente(cliente.getNombre());
        response.setTelefonoCliente(cliente.getTelefono());
        response.setEsPerfilEmpresa(cliente.isEsPerfilEmpresa());
        response.setNombreEmpresa(cliente.getNombreEmpresa());

        response.setTipoCombinacion(pedido.getTipoCombinacion());
        response.setPorcionDobleEnsalada(pedido.isPorcionDobleEnsalada());
        response.setHoraRetiro(pedido.getHoraRetiro());
        response.setObservaciones(pedido.getObservaciones());
        response.setPrecioTotal(pedido.getPrecioTotal());
        response.setEstado(pedido.getEstado());
        response.setFechaCreacion(pedido.getFechaCreacion());

        List<PedidoDetalleResponse> detallesResponse = pedido.getDetalles().stream()
                .map(this::toDetalleResponse)
                .toList();
        response.setDetalles(detallesResponse);

        return response;
    }

    public PedidoDetalleResponse toDetalleResponse(PedidoDetalle detalle) {
        PedidoDetalleResponse response = new PedidoDetalleResponse();

        response.setIdPedidoDetalle(detalle.getIdPedidoDetalle());
        response.setIdPlato(detalle.getIdPlato());
        response.setNombrePlato(detalle.getNombrePlato());
        response.setCategoriaPlato(detalle.getCategoriaPlato());
        response.setPrecioUnitario(detalle.getPrecioUnitario());
        response.setCantidad(detalle.getCantidad());
        response.setSubtotal(detalle.getPrecioUnitario() * detalle.getCantidad());

        return response;
    }

    public void updateEntity(PedidoRequest request, Pedido pedido, Cliente cliente, Integer precioTotal) {
        pedido.setCliente(cliente);
        pedido.setTipoCombinacion(request.getTipoCombinacion().trim().toUpperCase());
        pedido.setPorcionDobleEnsalada(Boolean.TRUE.equals(request.getPorcionDobleEnsalada()));
        pedido.setHoraRetiro(request.getHoraRetiro().trim());
        pedido.setObservaciones(request.getObservaciones() != null ? request.getObservaciones().trim() : "");
        pedido.setPrecioTotal(precioTotal);

        pedido.getDetalles().clear();
        for (PedidoDetalleRequest item : request.getDetalles()) {
            pedido.getDetalles().add(toDetalleEntity(item, pedido));
        }
    }

}