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

import com.casajojo.clientes.dto.request.ClienteRequest;
import com.casajojo.clientes.dto.response.ClienteResponse;
import com.casajojo.clientes.service.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Administración de clientes y perfiles con convenio empresa")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        return ResponseEntity.ok(clienteService.listarClientes());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar clientes activos")
    public ResponseEntity<List<ClienteResponse>> listarClientesActivos() {
        return ResponseEntity.ok(clienteService.listarClientesActivos());
    }

    @GetMapping("/{idCliente}")
    @Operation(summary = "Buscar cliente por ID")
    public ResponseEntity<ClienteResponse> buscarClientePorId(
            @PathVariable Integer idCliente) {
        return ResponseEntity.ok(clienteService.buscarClientePorId(idCliente));
    }

    @GetMapping("/telefono/{telefono}")
    @Operation(summary = "Buscar cliente por teléfono")
    public ResponseEntity<ClienteResponse> buscarClientePorTelefono(
            @PathVariable String telefono) {
        return ResponseEntity.ok(clienteService.buscarClientePorTelefono(telefono));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar clientes por nombre")
    public ResponseEntity<List<ClienteResponse>> buscarClientesPorNombre(
            @RequestParam String nombre) {
        return ResponseEntity.ok(clienteService.buscarClientesPorNombre(nombre));
    }

    @PostMapping
    @Operation(summary = "Crear un cliente")
    public ResponseEntity<ClienteResponse> crearCliente(
            @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clienteService.crearCliente(request));
    }

    @PostMapping("/ingreso")
    @Operation(summary = "Ingresar o registrar cliente por teléfono (LoginScreen)")
    public ResponseEntity<ClienteResponse> ingresarORegistrarCliente(
            @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(clienteService.ingresarORegistrarCliente(request));
    }

    @PutMapping("/{idCliente}")
    @Operation(summary = "Actualizar un cliente")
    public ResponseEntity<ClienteResponse> actualizarCliente(
            @PathVariable Integer idCliente,
            @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(clienteService.actualizarCliente(idCliente, request));
    }

    @PatchMapping("/{idCliente}/estado")
    @Operation(summary = "Cambiar estado activo/inactivo de un cliente")
    public ResponseEntity<ClienteResponse> cambiarEstadoCliente(
            @PathVariable Integer idCliente,
            @RequestParam boolean activo) {
        return ResponseEntity.ok(clienteService.cambiarEstadoCliente(idCliente, activo));
    }

    @DeleteMapping("/{idCliente}")
    @Operation(summary = "Eliminar lógicamente un cliente")
    public ResponseEntity<Void> eliminarCliente(
            @PathVariable Integer idCliente) {
        clienteService.eliminarCliente(idCliente);
        return ResponseEntity.noContent().build();
    }

}