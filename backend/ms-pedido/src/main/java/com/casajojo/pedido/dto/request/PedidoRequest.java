package com.casajojo.pedido.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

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

    // Identifica el menu diario seleccionado.
    @NotNull(message = "El menú es obligatorio")
    @Positive(message = "El ID del menú debe ser mayor a cero")
    private Integer idMenu;

    // Identifica la jornada del pedido.
    @NotNull(message = "La fecha del menú es obligatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaMenu;

    // Valida las combinaciones disponibles.
    @NotBlank(message = "El tipo de combinación es obligatorio")
    @Pattern(regexp = "^(ESTANDAR|DOBLE_PROTEINA|DOBLE_ACOMPANAMIENTO|SOLO_ENSALADA)$", message = "El tipo de combinación no es válido")
    private String tipoCombinacion = "ESTANDAR";

    @NotNull(message = "Debe indicar si incluye doble porción de ensalada")
    private Boolean porcionDobleEnsalada = false;

    // Hora programada para retirar el pedido.
    @NotNull(message = "La hora de retiro es obligatoria")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaRetiro;

    @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
    private String observaciones = "";

    // Valida la lista y cada uno de sus detalles.
    @NotEmpty(message = "El pedido debe incluir al menos un plato")
    private List<@NotNull(message = "El detalle del pedido no puede ser nulo") @Valid PedidoDetalleRequest> detalles;

}