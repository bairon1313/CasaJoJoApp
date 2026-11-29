package com.casajojo.pedido.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.casajojo.pedido.entity.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Lista todos los pedidos, priorizando las jornadas recientes.
    List<Pedido> findAllByOrderByFechaMenuDescHoraRetiroAsc();

    // Lista pedidos por estado y jornada.
    List<Pedido> findByEstadoOrderByFechaMenuDescHoraRetiroAsc(
            String estado
    );

    // Obtiene el historial de pedidos de un cliente.
    List<Pedido> findByCliente_IdClienteOrderByFechaCreacionDesc(
            Integer idCliente
    );

    // Lista los pedidos de una jornada por hora de retiro.
    List<Pedido> findByFechaMenuOrderByHoraRetiroAsc(
            LocalDate fechaMenu
    );

    // Filtra los pedidos de una jornada por estado.
    List<Pedido> findByFechaMenuAndEstadoOrderByHoraRetiroAsc(
            LocalDate fechaMenu,
            String estado
    );

    // Lista los pedidos operativos de caja y cocina.
    List<Pedido> findByFechaMenuAndEstadoInOrderByHoraRetiroAsc(
            LocalDate fechaMenu,
            List<String> estados
    );

}