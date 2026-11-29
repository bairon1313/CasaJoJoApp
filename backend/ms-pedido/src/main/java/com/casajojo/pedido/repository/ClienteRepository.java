package com.casajojo.pedido.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.casajojo.pedido.entity.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    // Lista todos los clientes activos.
    List<Cliente> findByActivoTrue();

    // Busca un cliente por su numero de telefono.
    Optional<Cliente> findByTelefono(String telefono);

    // Verifica si un telefono ya se encuentra registrado.
    boolean existsByTelefono(String telefono);

    // Busca clientes por coincidencias en el nombre.
    List<Cliente> findByNombreContainingIgnoreCase(String nombre);

}