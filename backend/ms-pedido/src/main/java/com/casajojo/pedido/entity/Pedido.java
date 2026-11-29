package com.casajojo.pedido.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pedido", schema = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    // Referencia logica al menu diario de ms-menu.
    @Column(name = "id_menu", nullable = false)
    private Integer idMenu;

    // Jornada a la que pertenece el pedido.
    @Column(name = "fecha_menu", nullable = false)
    private LocalDate fechaMenu;

    @Column(name = "tipo_combinacion", nullable = false, length = 30)
    private String tipoCombinacion = "ESTANDAR";

    @Column(name = "porcion_doble_ensalada", nullable = false)
    private boolean porcionDobleEnsalada = false;

    @Column(name = "hora_retiro", nullable = false)
    private LocalTime horaRetiro;

    @Column(name = "observaciones", nullable = false, length = 500)
    private String observaciones = "";

    // Total calculado por el backend.
    @Column(name = "precio_total", nullable = false)
    private Long precioTotal;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "RECIBIDO";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    // Control optimista de modificaciones simultaneas.
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @OneToMany(mappedBy = "pedido", cascade = { CascadeType.PERSIST,
            CascadeType.MERGE }, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PedidoDetalle> detalles = new ArrayList<>();

    // Registra las fechas antes de insertar el pedido.
    @PrePersist
    private void prePersist() {
        Instant ahora = Instant.now();
        this.fechaCreacion = ahora;
        this.fechaActualizacion = ahora;
    }

    // Actualiza la fecha antes de modificar el pedido.
    @PreUpdate
    private void preUpdate() {
        this.fechaActualizacion = Instant.now();
    }

}