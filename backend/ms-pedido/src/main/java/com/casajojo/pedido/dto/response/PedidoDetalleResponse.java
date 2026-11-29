package com.casajojo.pedido.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleResponse {

    // Identificacion del detalle del pedido.
    private Integer idPedidoDetalle;

    // Referencias al menu diario y al catalogo de platos.
    private Integer idMenuDetalle;
    private Integer idPlato;

    // Informacion historica del plato solicitado.
    private String nombrePlato;
    private String categoriaPlato;

    // Precio y cantidad de porciones.
    private Integer precioUnitario;
    private Integer cantidad;

    // Subtotal calculado por el backend.
    private Long subtotal;

}