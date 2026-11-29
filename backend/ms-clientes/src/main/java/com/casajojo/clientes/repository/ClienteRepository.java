package com.casajojo.clientes.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.casajojo.clientes.entity.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    List<Cliente> findByActivoTrue();

    Optional<Cliente> findByTelefono(String telefono);

    boolean existsByTelefono(String telefono);

    List<Cliente> findByNombreContainingIgnoreCase(String nombre);

}