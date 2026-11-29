package com.casajojo.clientes.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.casajojo.clientes.dto.request.PedidoDetalleRequest;
import com.casajojo.clientes.dto.request.PedidoRequest;
import com.casajojo.clientes.dto.response.PedidoResponse;
import com.casajojo.clientes.service.PedidoService;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    private PedidoController controller;
    private PedidoResponse sampleResponse;
    private PedidoRequest sampleRequest;

    @BeforeEach
    void setUp() {
        controller = new PedidoController(pedidoService);
        sampleResponse = new PedidoResponse(
                1, 1, "Juan Pérez", "12345678", false, "",
                "ESTANDAR", false, "13:00", "", 4000, "RECIBIDO",
                LocalDateTime.now(), List.of()
        );
        sampleRequest = new PedidoRequest(
                1, "ESTANDAR", false, "13:00", "",
                List.of(new PedidoDetalleRequest(1, "Carne Mechada", "PROTEINA", 4000, 1))
        );
    }

    @Test
    void endpointsDePedidosDebenResponderStatusCorrectos() {
        when(pedidoService.listarPedidos()).thenReturn(List.of(sampleResponse));
        when(pedidoService.buscarPedidoPorId(1)).thenReturn(sampleResponse);
        when(pedidoService.listarPedidosPorEstado("RECIBIDO")).thenReturn(List.of(sampleResponse));
        when(pedidoService.listarPedidosPorCliente(1)).thenReturn(List.of(sampleResponse));
        when(pedidoService.crearPedido(sampleRequest)).thenReturn(sampleResponse);
        when(pedidoService.actualizarPedido(1, sampleRequest)).thenReturn(sampleResponse);
        when(pedidoService.cambiarEstadoPedido(1, "EN_PREPARACION")).thenReturn(sampleResponse);

        assertEquals(HttpStatus.OK, controller.listarPedidos().getStatusCode());
        assertEquals(HttpStatus.OK, controller.buscarPedidoPorId(1).getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarPedidosPorEstado("RECIBIDO").getStatusCode());
        assertEquals(HttpStatus.OK, controller.listarPedidosPorCliente(1).getStatusCode());
        assertEquals(HttpStatus.CREATED, controller.crearPedido(sampleRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.actualizarPedido(1, sampleRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.cambiarEstadoPedido(1, "EN_PREPARACION").getStatusCode());

        ResponseEntity<Void> deleteResp = controller.eliminarPedido(1);
        assertEquals(HttpStatus.NO_CONTENT, deleteResp.getStatusCode());
        verify(pedidoService).eliminarPedido(1);
    }

}