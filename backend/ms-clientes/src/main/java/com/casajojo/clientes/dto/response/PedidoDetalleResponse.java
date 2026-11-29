package com.casajojo.clientes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleResponse {

    private Integer idPedidoDetalle;
    private Integer idPlato;
    private String nombrePlato;
    private String categoriaPlato;
    private Integer precioUnitario;
    private Integer cantidad;
    private Integer subtotal;

}