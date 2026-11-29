package com.casajojo.clientes.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoResponse {

    private Integer idPedido;

    // Información del cliente asociado.
    private Integer idCliente;
    private String nombreCliente;
    private String telefonoCliente;
    private boolean esPerfilEmpresa;
    private String nombreEmpresa;

    // Información de la comanda.
    private String tipoCombinacion;
    private boolean porcionDobleEnsalada;
    private String horaRetiro;
    private String observaciones;
    private Integer precioTotal;
    private String estado;
    private LocalDateTime fechaCreacion;

    private List<PedidoDetalleResponse> detalles;

}