package com.casajojo.pedido.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.casajojo.pedido.dto.request.PedidoRequest;
import com.casajojo.pedido.dto.response.PedidoResponse;
import com.casajojo.pedido.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Administración de pedidos, comandas y estados de retiro")
public class PedidoController {

    private final PedidoService pedidoService;

    // =============================================
    // CONSULTAS DE PEDIDOS
    // =============================================

    @GetMapping
    @Operation(summary = "Listar pedidos ordenados por jornada y hora de retiro")
    public ResponseEntity<List<PedidoResponse>> listarPedidos() {

        return ResponseEntity.ok(
                pedidoService.listarPedidos());
    }

    @GetMapping("/{idPedido}")
    @Operation(summary = "Buscar pedido por ID")
    public ResponseEntity<PedidoResponse> buscarPedidoPorId(
            @PathVariable Integer idPedido) {

        return ResponseEntity.ok(
                pedidoService.buscarPedidoPorId(idPedido));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar pedidos por estado, incluyendo cancelados")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorEstado(
            @PathVariable String estado) {

        return ResponseEntity.ok(
                pedidoService.listarPedidosPorEstado(estado));
    }

    @GetMapping("/cliente/{idCliente}")
    @Operation(summary = "Listar historial de pedidos de un cliente")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorCliente(
            @PathVariable Integer idCliente) {

        return ResponseEntity.ok(
                pedidoService.listarPedidosPorCliente(idCliente));
    }

    @GetMapping("/jornada")
    @Operation(summary = "Listar pedidos de una jornada determinada")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorJornada(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaMenu) {

        return ResponseEntity.ok(
                pedidoService.listarPedidosPorJornada(fechaMenu));
    }

    @GetMapping("/jornada/estado")
    @Operation(summary = "Listar pedidos filtrados por jornada y estado")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorJornadaYEstado(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaMenu,
            @RequestParam String estado) {

        return ResponseEntity.ok(
                pedidoService.listarPedidosPorJornadaYEstado(
                        fechaMenu, estado));
    }

    @GetMapping("/operativos")
    @Operation(summary = "Listar pedidos pendientes de atención en caja y cocina")
    public ResponseEntity<List<PedidoResponse>> listarPedidosOperativos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaMenu) {

        return ResponseEntity.ok(
                pedidoService.listarPedidosOperativos(fechaMenu));
    }

    // =============================================
    // CREACION Y MODIFICACION DE PEDIDOS
    // =============================================

    @PostMapping
    @Operation(summary = "Crear un pedido con los precios oficiales del menú")
    public ResponseEntity<PedidoResponse> crearPedido(
            @Valid @RequestBody PedidoRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crearPedido(request));
    }

    @PutMapping("/{idPedido}")
    @Operation(summary = "Actualizar un pedido recibido antes de las 12:00 de su jornada")
    public ResponseEntity<PedidoResponse> actualizarPedido(
            @PathVariable Integer idPedido,
            @Valid @RequestBody PedidoRequest request) {

        return ResponseEntity.ok(
                pedidoService.actualizarPedido(idPedido, request));
    }

    // =============================================
    // CAMBIOS DE ESTADO Y CANCELACION
    // =============================================

    @PatchMapping("/{idPedido}/estado")
    @Operation(summary = "Cambiar el estado respetando las transiciones permitidas")
    public ResponseEntity<PedidoResponse> cambiarEstadoPedido(
            @PathVariable Integer idPedido,
            @RequestParam String estado) {

        return ResponseEntity.ok(
                pedidoService.cambiarEstadoPedido(idPedido, estado));
    }

    @PatchMapping("/{idPedido}/cancelar")
    @Operation(summary = "Cancelar un pedido recibido antes de las 12:00 de su jornada")
    public ResponseEntity<PedidoResponse> cancelarPedido(
            @PathVariable Integer idPedido) {

        return ResponseEntity.ok(
                pedidoService.cancelarPedido(idPedido));
    }

    @DeleteMapping("/{idPedido}")
    @Operation(summary = "Cancelar un pedido sin eliminar su historial")
    public ResponseEntity<Void> eliminarPedido(
            @PathVariable Integer idPedido) {

        pedidoService.eliminarPedido(idPedido);

        return ResponseEntity.noContent().build();
    }

}