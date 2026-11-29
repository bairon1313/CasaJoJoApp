package com.casajojo.pedido.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cliente", schema = "pedido")
public class Cliente {

    // Identificador generado automaticamente por PostgreSQL.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    // El telefono debe ser unico para cada cliente.
    @Column(name = "telefono", nullable = false, unique = true, length = 20)
    private String telefono;

    // Permite desactivar clientes sin eliminar su historial.
    @Column(name = "activo", nullable = false)
    private boolean activo = true;

}