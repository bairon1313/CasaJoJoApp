package com.casajojo.pedido.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoResponse {

    // Identificacion del pedido.
    private Integer idPedido;

    // Informacion del cliente.
    private Integer idCliente;
    private String nombreCliente;
    private String telefonoCliente;

    // Informacion del menu diario.
    private Integer idMenu;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaMenu;

    // Informacion general de la comanda.
    private String tipoCombinacion;
    private boolean porcionDobleEnsalada;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaRetiro;

    private String observaciones;
    private Long precioTotal;
    private String estado;

    // Fechas de registro y modificacion.
    private Instant fechaCreacion;
    private Instant fechaActualizacion;

    // Indica si el pedido supera las cinco unidades.
    private boolean pedidoMasivo;

    // Platos y cantidades solicitadas.
    private List<PedidoDetalleResponse> detalles;

}