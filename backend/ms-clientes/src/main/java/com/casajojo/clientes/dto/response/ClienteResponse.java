package com.casajojo.clientes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {

    private Integer idCliente;
    private String nombre;
    private String telefono;
    private boolean esPerfilEmpresa;
    private String nombreEmpresa;
    private boolean activo;

}