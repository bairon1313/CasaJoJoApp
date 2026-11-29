package com.casajojo.pedido.dto.external;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuDetalleDto {

    // Identificacion del detalle y del menu diario.
    private Integer idMenuDetalle;
    private Integer idMenu;
    private LocalDate fechaMenu;

    // Informacion del plato.
    private Integer idPlato;
    private String nombrePlato;
    private String descripcion;

    // Informacion de la categoria.
    private Integer idCategoria;
    private String codigoCategoria;
    private String nombreCategoria;

    // Precio oficial y disponibilidad del plato.
    private Integer precioMenu;
    private Boolean disponible;

}