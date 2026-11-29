package com.casajojo.clientes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.casajojo.clientes.entity.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByHoraRetiroAsc();

    List<Pedido> findByEstadoOrderByHoraRetiroAsc(String estado);

    List<Pedido> findByCliente_IdClienteOrderByFechaCreacionDesc(Integer idCliente);

}