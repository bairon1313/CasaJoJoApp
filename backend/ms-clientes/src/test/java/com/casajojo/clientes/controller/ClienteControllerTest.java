package com.casajojo.clientes.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.casajojo.clientes.dto.request.ClienteRequest;
import com.casajojo.clientes.dto.response.ClienteResponse;
import com.casajojo.clientes.service.ClienteService;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    private ClienteController controller;
    private ClienteResponse sampleResponse;
    private ClienteRequest sampleRequest;

    @BeforeEach
    void setUp() {
        controller = new ClienteController(clienteService);
        sampleResponse = new ClienteResponse(1, "Juan Pérez", "12345678", false, "", true);
        sampleRequest = new ClienteRequest("Juan Pérez", "12345678", false, "", true);
    }

    @Test
    void endpointsDeClientesDebenResponderStatusCorrectos() {
        when(clienteService.listarClientes()).thenReturn(List.of(sampleResponse));
        when(clienteService.listarClientesActivos()).thenReturn(List.of(sampleResponse));
        when(clienteService.buscarClientePorId(1)).thenReturn(sampleResponse);
        when(clienteService.buscarClientePorTelefono("12345678")).thenReturn(sampleResponse);
        when(clienteService.buscarClientesPorNombre("Juan")).thenReturn(List.of(sampleResponse));
        when(clienteService.crearCliente(sampleRequest)).thenReturn(sampleResponse);
        when(clienteService.ingresarORegistrarCliente(sampleRequest)).thenReturn(sampleResponse);
        when(clienteService.actualizarCliente(1, sampleRequest)).thenReturn(sampleResponse);
        when(clienteService.cambiarEstadoCliente(1, false)).thenReturn(sampleResponse);

        assertEquals(HttpStatus.OK, controller.listarClientes().getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarClientesActivos().getStatusCode());
        assertEquals(HttpStatus.OK, controller.buscarClientePorId(1).getStatusCode());
        assertEquals(HttpStatus.OK, controller.buscarClientePorTelefono("12345678").getStatusCode());
        assertEquals(HttpStatus.OK, controller.buscarClientesPorNombre("Juan").getStatusCode());
        assertEquals(HttpStatus.CREATED, controller.crearCliente(sampleRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.ingresarORegistrarCliente(sampleRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.actualizarCliente(1, sampleRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.cambiarEstadoCliente(1, false).getStatusCode());

        ResponseEntity<Void> deleteResp = controller.eliminarCliente(1);
        assertEquals(HttpStatus.NO_CONTENT, deleteResp.getStatusCode());
        verify(clienteService).eliminarCliente(1);
    }

}