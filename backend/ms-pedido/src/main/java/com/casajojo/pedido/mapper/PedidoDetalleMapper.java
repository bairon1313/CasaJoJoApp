package com.casajojo.pedido.mapper;

import org.springframework.stereotype.Component;

import com.casajojo.pedido.dto.request.PedidoDetalleRequest;
import com.casajojo.pedido.dto.response.PedidoDetalleResponse;
import com.casajojo.pedido.entity.Pedido;
import com.casajojo.pedido.entity.PedidoDetalle;

@Component
public class PedidoDetalleMapper {

    // Convierte los datos validados del plato en una entidad.
    public PedidoDetalle toEntity(
            PedidoDetalleRequest request,
            Pedido pedido,
            Integer idPlato,
            String nombrePlato,
            String categoriaPlato,
            Integer precioUnitario) {

        PedidoDetalle detalle = new PedidoDetalle();

        detalle.setPedido(pedido);
        detalle.setIdMenuDetalle(request.getIdMenuDetalle());
        detalle.setIdPlato(idPlato);
        detalle.setNombrePlato(nombrePlato);
        detalle.setCategoriaPlato(categoriaPlato);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setCantidad(request.getCantidad());

        return detalle;
    }

    // Convierte la entidad en un DTO Response.
    public PedidoDetalleResponse toResponse(PedidoDetalle detalle) {

        PedidoDetalleResponse response = new PedidoDetalleResponse();

        response.setIdPedidoDetalle(detalle.getIdPedidoDetalle());
        response.setIdMenuDetalle(detalle.getIdMenuDetalle());
        response.setIdPlato(detalle.getIdPlato());
        response.setNombrePlato(detalle.getNombrePlato());
        response.setCategoriaPlato(detalle.getCategoriaPlato());
        response.setPrecioUnitario(detalle.getPrecioUnitario());
        response.setCantidad(detalle.getCantidad());

        // Calcula el subtotal evitando desbordamientos de Integer.
        long subtotal = (long) detalle.getPrecioUnitario()
                * detalle.getCantidad();

        response.setSubtotal(subtotal);

        return response;
    }

}