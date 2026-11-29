package com.casajojo.pedido.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {
    // Informacion del cliente retornada por la API.
    private Integer idCliente;
    private String nombre;
    private String telefono;

    // Estado actual del cliente.
    private boolean activo;

}