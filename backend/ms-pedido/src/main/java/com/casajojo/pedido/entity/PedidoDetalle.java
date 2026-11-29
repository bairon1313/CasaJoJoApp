package com.casajojo.pedido.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pedido_detalle", schema = "pedido", uniqueConstraints = {
        @UniqueConstraint(name = "uq_pedido_detalle_menu", columnNames = { "id_pedido", "id_menu_detalle" })
})
public class PedidoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido_detalle")
    private Integer idPedidoDetalle;

    // Relacion con la comanda del cliente.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    // Referencia al detalle del menu diario de ms-menu.
    @Column(name = "id_menu_detalle", nullable = false)
    private Integer idMenuDetalle;

    // Referencia logica al catalogo de platos de ms-menu.
    @Column(name = "id_plato", nullable = false)
    private Integer idPlato;

    // Datos historicos del plato al momento de la compra.
    @Column(name = "nombre_plato", nullable = false, length = 100)
    private String nombrePlato;

    @Column(name = "categoria_plato", nullable = false, length = 30)
    private String categoriaPlato;

    @Column(name = "precio_unitario", nullable = false)
    private Integer precioUnitario;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad = 1;

}