package com.casajojo.pedido.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleRequest {

    // Identifica el plato dentro del menu diario.
    @NotNull(message = "El ID del detalle del menú es obligatorio")
    @Positive(message = "El ID del detalle del menú debe ser mayor a cero")
    private Integer idMenuDetalle;

    // Cantidad de porciones solicitadas.
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    private Integer cantidad = 1;

}