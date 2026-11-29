package com.casajojo.pedido.dto.external;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuDiarioDto {

    // Informacion del menu diario recibida desde ms-menu.
    private Integer idMenu;
    private LocalDate fechaMenu;
    private String estado;

}