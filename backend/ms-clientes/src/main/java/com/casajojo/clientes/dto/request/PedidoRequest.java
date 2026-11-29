package com.casajojo.clientes.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoRequest {

    @NotNull(message = "El cliente es obligatorio")
    @Positive(message = "El ID del cliente debe ser mayor a cero")
    private Integer idCliente;

    @NotBlank(message = "El tipo de combinación es obligatorio")
    private String tipoCombinacion = "ESTANDAR";

    @NotNull(message = "Debe indicar si incluye doble porción de ensalada")
    private Boolean porcionDobleEnsalada = false;

    @NotBlank(message = "La hora de retiro es obligatoria")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "La hora de retiro debe tener formato HH:mm")
    private String horaRetiro;

    @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
    private String observaciones = "";

    @NotEmpty(message = "El pedido debe incluir al menos un plato")
    @Valid
    private List<PedidoDetalleRequest> detalles;

}