package com.casajojo.pedido.dto.request;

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

    // Valida el nombre del cliente.
    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M} '\\-]*$", message = "El nombre no puede contener números ni símbolos inválidos")
    private String nombre;

    // Valida el formato de celular chileno.
    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^(\\+56)?9[0-9]{8}$", message = "El teléfono debe tener el formato 912345678 o +56912345678")
    private String telefono;

    // Indica si el cliente se encuentra activo.
    @NotNull(message = "Debe indicar el estado del cliente")
    private Boolean activo = true;

}