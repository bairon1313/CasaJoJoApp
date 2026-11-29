package com.casajojo.clientes.controller;

import java.util.List;

import jakarta.validation.Valid;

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

import com.casajojo.clientes.dto.request.PedidoRequest;
import com.casajojo.clientes.dto.response.PedidoResponse;
import com.casajojo.clientes.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Administración de comandas y estados de retiro en local")
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    @Operation(summary = "Listar todos los pedidos ordenados por hora de retiro")
    public ResponseEntity<List<PedidoResponse>> listarPedidos() {
        return ResponseEntity.ok(pedidoService.listarPedidos());
    }

    @GetMapping("/{idPedido}")
    @Operation(summary = "Buscar pedido por ID")
    public ResponseEntity<PedidoResponse> buscarPedidoPorId(
            @PathVariable Integer idPedido) {
        return ResponseEntity.ok(pedidoService.buscarPedidoPorId(idPedido));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar pedidos por estado (RECIBIDO, EN_PREPARACION, LISTO, ENTREGADO)")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorEstado(
            @PathVariable String estado) {
        return ResponseEntity.ok(pedidoService.listarPedidosPorEstado(estado));
    }

    @GetMapping("/cliente/{idCliente}")
    @Operation(summary = "Listar historial de pedidos de un cliente")
    public ResponseEntity<List<PedidoResponse>> listarPedidosPorCliente(
            @PathVariable Integer idCliente) {
        return ResponseEntity.ok(pedidoService.listarPedidosPorCliente(idCliente));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo pedido/comanda")
    public ResponseEntity<PedidoResponse> crearPedido(
            @Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crearPedido(request));
    }

    @PutMapping("/{idPedido}")
    @Operation(summary = "Actualizar un pedido existente")
    public ResponseEntity<PedidoResponse> actualizarPedido(
            @PathVariable Integer idPedido,
            @Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.ok(pedidoService.actualizarPedido(idPedido, request));
    }

    @PatchMapping("/{idPedido}/estado")
    @Operation(summary = "Cambiar estado de un pedido desde Caja")
    public ResponseEntity<PedidoResponse> cambiarEstadoPedido(
            @PathVariable Integer idPedido,
            @RequestParam String estado) {
        return ResponseEntity.ok(pedidoService.cambiarEstadoPedido(idPedido, estado));
    }

    @DeleteMapping("/{idPedido}")
    @Operation(summary = "Eliminar un pedido no entregado")
    public ResponseEntity<Void> eliminarPedido(
            @PathVariable Integer idPedido) {
        pedidoService.eliminarPedido(idPedido);
        return ResponseEntity.noContent().build();
    }

}