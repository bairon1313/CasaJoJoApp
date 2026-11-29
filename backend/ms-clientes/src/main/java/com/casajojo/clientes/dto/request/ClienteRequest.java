package com.casajojo.clientes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9]{8}$", message = "El teléfono debe tener exactamente 8 dígitos")
    private String telefono;

    @NotNull(message = "Debe indicar si es perfil empresa")
    private Boolean esPerfilEmpresa = false;

    @Size(max = 120, message = "El nombre de la empresa no puede superar los 120 caracteres")
    private String nombreEmpresa = "";

    @NotNull(message = "Debe indicar el estado del cliente")
    private Boolean activo = true;

}