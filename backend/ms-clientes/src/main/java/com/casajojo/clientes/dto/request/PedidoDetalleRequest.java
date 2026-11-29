package com.casajojo.clientes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleRequest {

    @NotNull(message = "El ID del plato es obligatorio")
    @Positive(message = "El ID del plato debe ser mayor a cero")
    private Integer idPlato;

    @NotBlank(message = "El nombre del plato es obligatorio")
    @Size(max = 100, message = "El nombre del plato no puede superar los 100 caracteres")
    private String nombrePlato;

    @NotBlank(message = "La categoría del plato es obligatoria")
    @Size(max = 30, message = "La categoría no puede superar los 30 caracteres")
    private String categoriaPlato;

    @NotNull(message = "El precio unitario es obligatorio")
    @PositiveOrZero(message = "El precio unitario no puede ser negativo")
    private Integer precioUnitario;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    private Integer cantidad = 1;

}