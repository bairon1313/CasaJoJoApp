package com.casajojo.clientes.mapper;

import org.springframework.stereotype.Component;

import com.casajojo.clientes.dto.request.ClienteRequest;
import com.casajojo.clientes.dto.response.ClienteResponse;
import com.casajojo.clientes.entity.Cliente;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();

        cliente.setNombre(request.getNombre().trim());
        cliente.setTelefono(request.getTelefono().trim());
        cliente.setEsPerfilEmpresa(Boolean.TRUE.equals(request.getEsPerfilEmpresa()));
        cliente.setNombreEmpresa(
                Boolean.TRUE.equals(request.getEsPerfilEmpresa()) && request.getNombreEmpresa() != null
                        ? request.getNombreEmpresa().trim()
                        : ""
        );
        cliente.setActivo(Boolean.TRUE.equals(request.getActivo()));

        return cliente;
    }

    public ClienteResponse toResponse(Cliente cliente) {
        ClienteResponse response = new ClienteResponse();

        response.setIdCliente(cliente.getIdCliente());
        response.setNombre(cliente.getNombre());
        response.setTelefono(cliente.getTelefono());
        response.setEsPerfilEmpresa(cliente.isEsPerfilEmpresa());
        response.setNombreEmpresa(cliente.getNombreEmpresa());
        response.setActivo(cliente.isActivo());

        return response;
    }

    public void updateEntity(ClienteRequest request, Cliente cliente) {
        cliente.setNombre(request.getNombre().trim());
        cliente.setTelefono(request.getTelefono().trim());
        cliente.setEsPerfilEmpresa(Boolean.TRUE.equals(request.getEsPerfilEmpresa()));
        cliente.setNombreEmpresa(
                Boolean.TRUE.equals(request.getEsPerfilEmpresa()) && request.getNombreEmpresa() != null
                        ? request.getNombreEmpresa().trim()
                        : ""
        );
        cliente.setActivo(Boolean.TRUE.equals(request.getActivo()));
    }

}