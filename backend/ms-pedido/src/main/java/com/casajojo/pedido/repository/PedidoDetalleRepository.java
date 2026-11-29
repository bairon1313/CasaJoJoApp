package com.casajojo.pedido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.casajojo.pedido.entity.PedidoDetalle;

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Integer> {

    // Obtiene todos los detalles asociados a un pedido.
    List<PedidoDetalle> findByPedido_IdPedido(Integer idPedido);

}