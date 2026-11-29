package com.casajojo.clientes.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.casajojo.clientes.dto.request.ClienteRequest;
import com.casajojo.clientes.dto.response.ClienteResponse;
import com.casajojo.clientes.entity.Cliente;
import com.casajojo.clientes.exception.BusinessException;
import com.casajojo.clientes.exception.ResourceConflictException;
import com.casajojo.clientes.exception.ResourceNotFoundException;
import com.casajojo.clientes.mapper.ClienteMapper;
import com.casajojo.clientes.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientesActivos() {
        return clienteRepository.findByActivoTrue().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarClientePorId(Integer idCliente) {
        Cliente cliente = obtenerClienteEntidad(idCliente);
        return clienteMapper.toResponse(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarClientePorTelefono(String telefono) {
        Cliente cliente = clienteRepository.findByTelefono(telefono.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró un cliente con teléfono " + telefono));
        return clienteMapper.toResponse(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarClientesPorNombre(String nombre) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre.trim()).stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional
    public ClienteResponse crearCliente(ClienteRequest request) {
        validarDatosEmpresa(request);

        String telefonoLimpio = request.getTelefono().trim();
        if (clienteRepository.existsByTelefono(telefonoLimpio)) {
            throw new ResourceConflictException(
                    "Ya existe un cliente registrado con el teléfono " + telefonoLimpio);
        }

        Cliente cliente = clienteMapper.toEntity(request);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    // Endpoint pensado para LoginScreen: si el teléfono existe, actualiza datos y retorna el cliente; si no, lo crea.
    @Transactional
    public ClienteResponse ingresarORegistrarCliente(ClienteRequest request) {
        validarDatosEmpresa(request);

        String telefonoLimpio = request.getTelefono().trim();
        Cliente cliente = clienteRepository.findByTelefono(telefonoLimpio)
                .map(existente -> {
                    clienteMapper.updateEntity(request, existente);
                    existente.setActivo(true);
                    return existente;
                })
                .orElseGet(() -> clienteMapper.toEntity(request));

        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizarCliente(Integer idCliente, ClienteRequest request) {
        validarDatosEmpresa(request);

        Cliente cliente = obtenerClienteEntidad(idCliente);
        String nuevoTelefono = request.getTelefono().trim();

        if (!cliente.getTelefono().equals(nuevoTelefono)
                && clienteRepository.existsByTelefono(nuevoTelefono)) {
            throw new ResourceConflictException(
                    "Ya existe otro cliente registrado con el teléfono " + nuevoTelefono);
        }

        clienteMapper.updateEntity(request, cliente);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse cambiarEstadoCliente(Integer idCliente, boolean activo) {
        Cliente cliente = obtenerClienteEntidad(idCliente);
        cliente.setActivo(activo);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminarCliente(Integer idCliente) {
        Cliente cliente = obtenerClienteEntidad(idCliente);
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    private Cliente obtenerClienteEntidad(Integer idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el cliente con ID " + idCliente));
    }

    private void validarDatosEmpresa(ClienteRequest request) {
        if (Boolean.TRUE.equals(request.getEsPerfilEmpresa())
                && (request.getNombreEmpresa() == null || request.getNombreEmpresa().trim().isEmpty())) {
            throw new BusinessException(
                    "Debe ingresar el nombre de la empresa para un cliente con convenio");
        }
    }

}