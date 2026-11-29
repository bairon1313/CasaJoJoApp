package com.casajojo.pedido.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.casajojo.pedido.dto.request.ClienteRequest;
import com.casajojo.pedido.dto.response.ClienteResponse;
import com.casajojo.pedido.entity.Cliente;
import com.casajojo.pedido.exception.BusinessException;
import com.casajojo.pedido.exception.ResourceConflictException;
import com.casajojo.pedido.exception.ResourceNotFoundException;
import com.casajojo.pedido.mapper.ClienteMapper;
import com.casajojo.pedido.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    // Lista todos los clientes registrados.
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    // Lista solamente los clientes activos.
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientesActivos() {
        return clienteRepository.findByActivoTrue().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    // Busca un cliente mediante su identificador.
    @Transactional(readOnly = true)
    public ClienteResponse buscarClientePorId(Integer idCliente) {
        Cliente cliente = obtenerClienteEntidad(idCliente);

        return clienteMapper.toResponse(cliente);
    }

    // Busca un cliente utilizando su telefono normalizado.
    @Transactional(readOnly = true)
    public ClienteResponse buscarClientePorTelefono(String telefono) {

        String telefonoNormalizado = normalizarTelefono(telefono);

        Cliente cliente = clienteRepository
                .findByTelefono(telefonoNormalizado)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró un cliente con el teléfono indicado"));

        return clienteMapper.toResponse(cliente);
    }

    // Busca clientes por coincidencias en el nombre.
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarClientesPorNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(
                    "Debe ingresar un nombre para realizar la búsqueda");
        }

        return clienteRepository
                .findByNombreContainingIgnoreCase(nombre.trim())
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    // Registra un nuevo cliente evitando telefonos duplicados.
    @Transactional
    public ClienteResponse crearCliente(ClienteRequest request) {

        String telefonoNormalizado = normalizarTelefono(request.getTelefono());

        if (clienteRepository.existsByTelefono(telefonoNormalizado)) {
            throw new ResourceConflictException(
                    "Ya existe un cliente registrado con el teléfono indicado");
        }

        Cliente cliente = clienteMapper.toEntity(request);
        cliente.setTelefono(telefonoNormalizado);

        return clienteMapper.toResponse(
                clienteRepository.save(cliente));
    }

    // Identifica un cliente existente o registra uno nuevo.
    @Transactional
    public ClienteResponse ingresarORegistrarCliente(
            ClienteRequest request) {

        String telefonoNormalizado = normalizarTelefono(request.getTelefono());

        Cliente cliente = clienteRepository
                .findByTelefono(telefonoNormalizado)
                .orElse(null);

        if (cliente != null) {

            // Impide reactivar clientes mediante el ingreso.
            if (!cliente.isActivo()) {
                throw new BusinessException(
                        "El cliente se encuentra inactivo");
            }

            // Conserva los datos del cliente existente.
            return clienteMapper.toResponse(cliente);
        }

        // Los nuevos clientes ingresan como activos.
        Cliente nuevoCliente = clienteMapper.toEntity(request);

        nuevoCliente.setTelefono(telefonoNormalizado);
        nuevoCliente.setActivo(true);

        return clienteMapper.toResponse(
                clienteRepository.save(nuevoCliente));
    }

    // Actualiza los datos personales de un cliente.
    @Transactional
    public ClienteResponse actualizarCliente(
            Integer idCliente, ClienteRequest request) {

        Cliente cliente = obtenerClienteEntidad(idCliente);

        String nuevoTelefono = normalizarTelefono(request.getTelefono());

        if (!cliente.getTelefono().equals(nuevoTelefono)
                && clienteRepository.existsByTelefono(nuevoTelefono)) {

            throw new ResourceConflictException(
                    "Ya existe otro cliente registrado con el teléfono indicado");
        }

        // Conserva el estado original del cliente.
        boolean estadoActual = cliente.isActivo();

        clienteMapper.updateEntity(request, cliente);

        cliente.setTelefono(nuevoTelefono);
        cliente.setActivo(estadoActual);

        return clienteMapper.toResponse(
                clienteRepository.save(cliente));
    }

    // Activa o desactiva un cliente.
    @Transactional
    public ClienteResponse cambiarEstadoCliente(
            Integer idCliente, boolean activo) {

        Cliente cliente = obtenerClienteEntidad(idCliente);

        cliente.setActivo(activo);

        return clienteMapper.toResponse(
                clienteRepository.save(cliente));
    }

    // Realiza una eliminacion logica del cliente.
    @Transactional
    public void eliminarCliente(Integer idCliente) {

        Cliente cliente = obtenerClienteEntidad(idCliente);

        cliente.setActivo(false);

        clienteRepository.save(cliente);
    }

    // Obtiene la entidad o genera un error si no existe.
    private Cliente obtenerClienteEntidad(Integer idCliente) {

        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el cliente con ID " + idCliente));
    }

    // Valida y normaliza el telefono al formato internacional.
    private String normalizarTelefono(String telefono) {

        if (telefono == null || telefono.isBlank()) {
            throw new BusinessException(
                    "El teléfono es obligatorio");
        }

        String telefonoLimpio = telefono.trim();

        if (!telefonoLimpio.matches("^(\\+56)?9[0-9]{8}$")) {
            throw new BusinessException(
                    "El teléfono debe tener el formato 912345678 o +56912345678");
        }

        if (telefonoLimpio.startsWith("+56")) {
            return telefonoLimpio;
        }

        return "+56" + telefonoLimpio;
    }

}