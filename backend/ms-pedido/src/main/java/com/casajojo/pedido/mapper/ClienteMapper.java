package com.casajojo.pedido.mapper;

import org.springframework.stereotype.Component;

import com.casajojo.pedido.dto.request.ClienteRequest;
import com.casajojo.pedido.dto.response.ClienteResponse;
import com.casajojo.pedido.entity.Cliente;

@Component
public class ClienteMapper {

    // Convierte un DTO Request en una entidad Cliente.
    public Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();

        cliente.setNombre(request.getNombre().trim());
        cliente.setTelefono(request.getTelefono().trim());
        cliente.setActivo(Boolean.TRUE.equals(request.getActivo()));

        return cliente;
    }

    // Convierte una entidad Cliente en un DTO Response.
    public ClienteResponse toResponse(Cliente cliente) {
        ClienteResponse response = new ClienteResponse();

        response.setIdCliente(cliente.getIdCliente());
        response.setNombre(cliente.getNombre());
        response.setTelefono(cliente.getTelefono());
        response.setActivo(cliente.isActivo());

        return response;
    }

    // Actualiza los datos de un cliente existente.
    public void updateEntity(ClienteRequest request, Cliente cliente) {
        cliente.setNombre(request.getNombre().trim());
        cliente.setTelefono(request.getTelefono().trim());
        cliente.setActivo(Boolean.TRUE.equals(request.getActivo()));
    }

}