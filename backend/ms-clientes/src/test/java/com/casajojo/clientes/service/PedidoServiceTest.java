package com.casajojo.clientes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.casajojo.clientes.dto.request.PedidoDetalleRequest;
import com.casajojo.clientes.dto.request.PedidoRequest;
import com.casajojo.clientes.dto.response.PedidoResponse;
import com.casajojo.clientes.entity.Cliente;
import com.casajojo.clientes.entity.Pedido;
import com.casajojo.clientes.entity.PedidoDetalle;
import com.casajojo.clientes.exception.BusinessException;
import com.casajojo.clientes.exception.ResourceNotFoundException;
import com.casajojo.clientes.mapper.PedidoMapper;
import com.casajojo.clientes.repository.ClienteRepository;
import com.casajojo.clientes.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    private PedidoMapper pedidoMapper;
    private PedidoService pedidoService;

    private Cliente clienteActivo;

    @BeforeEach
    void setUp() {
        pedidoMapper = new PedidoMapper();
        pedidoService = new PedidoService(pedidoRepository, clienteRepository, pedidoMapper);
        clienteActivo = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
    }

    private Pedido crearPedidoEntidad(Integer id, String estado) {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(id);
        pedido.setCliente(clienteActivo);
        pedido.setTipoCombinacion("ESTANDAR");
        pedido.setPorcionDobleEnsalada(false);
        pedido.setHoraRetiro("13:00");
        pedido.setObservaciones("Sin sal");
        pedido.setPrecioTotal(5500);
        pedido.setEstado(estado);
        pedido.setFechaCreacion(LocalDateTime.now());

        PedidoDetalle detalle = new PedidoDetalle();
        detalle.setIdPedidoDetalle(1);
        detalle.setPedido(pedido);
        detalle.setIdPlato(1);
        detalle.setNombrePlato("Carne Mechada");
        detalle.setCategoriaPlato("PROTEINA");
        detalle.setPrecioUnitario(4000);
        detalle.setCantidad(1);

        List<PedidoDetalle> detalles = new ArrayList<>();
        detalles.add(detalle);
        pedido.setDetalles(detalles);
        return pedido;
    }

    private PedidoRequest crearPedidoRequest(String horaRetiro, String combinacion) {
        List<PedidoDetalleRequest> detalles = List.of(
                new PedidoDetalleRequest(1, "Carne Mechada", "PROTEINA", 4000, 1),
                new PedidoDetalleRequest(6, "Arroz Primavera", "ACOMPAÑAMIENTO", 1500, 1)
        );
        return new PedidoRequest(1, combinacion, false, horaRetiro, "Sin sal", detalles);
    }

    @Test
    void listarPedidosDebeRetornarOrdenados() {
        when(pedidoRepository.findAllByOrderByHoraRetiroAsc()).thenReturn(List.of(crearPedidoEntidad(1, "RECIBIDO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidos();

        assertEquals(1, resultado.size());
        assertEquals("13:00", resultado.get(0).getHoraRetiro());
    }

    @Test
    void listarPedidosPorEstadoDebeValidarYRetornar() {
        when(pedidoRepository.findByEstadoOrderByHoraRetiroAsc("EN_PREPARACION"))
                .thenReturn(List.of(crearPedidoEntidad(1, "EN_PREPARACION")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorEstado("en_preparacion");

        assertEquals(1, resultado.size());
        assertEquals("EN_PREPARACION", resultado.get(0).getEstado());
    }

    @Test
    void listarPedidosPorClienteDebeRetornarHistorial() {
        when(clienteRepository.existsById(1)).thenReturn(true);
        when(pedidoRepository.findByCliente_IdClienteOrderByFechaCreacionDesc(1))
                .thenReturn(List.of(crearPedidoEntidad(1, "RECIBIDO")));

        List<PedidoResponse> resultado = pedidoService.listarPedidosPorCliente(1);

        assertEquals(1, resultado.size());
    }

    @Test
    void listarPedidosPorClienteInexistenteDebeLanzarNotFound() {
        when(clienteRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.listarPedidosPorCliente(99));
    }

    @Test
    void buscarPedidoPorIdInexistenteDebeLanzarNotFound() {
        when(pedidoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.buscarPedidoPorId(99));
    }

    @Test
    void crearPedidoValidoDebeCalcularTotalYGuardar() {
        PedidoRequest request = crearPedidoRequest("13:30", "ESTANDAR");
        when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteActivo));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setIdPedido(10);
            return p;
        });

        PedidoResponse resultado = pedidoService.crearPedido(request);

        assertEquals(10, resultado.getIdPedido());
        assertEquals(5500, resultado.getPrecioTotal());
        assertEquals("RECIBIDO", resultado.getEstado());
        assertEquals(2, resultado.getDetalles().size());
    }

    @Test
    void crearPedidoFueraDeHorarioDebeLanzarBusinessException() {
        PedidoRequest request = crearPedidoRequest("16:30", "ESTANDAR");
        when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteActivo));

        assertThrows(BusinessException.class, () -> pedidoService.crearPedido(request));
    }

    @Test
    void crearPedidoConCombinacionInvalidaDebeLanzarBusinessException() {
        PedidoRequest request = crearPedidoRequest("12:00", "COMBO_INVALIDO");
        when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteActivo));

        assertThrows(BusinessException.class, () -> pedidoService.crearPedido(request));
    }

    @Test
    void crearPedidoConClienteInactivoDebeLanzarBusinessException() {
        Cliente inactivo = new Cliente(2, "Inactivo", "11112222", false, "", false);
        PedidoRequest request = crearPedidoRequest("12:00", "ESTANDAR");
        request.setIdCliente(2);
        when(clienteRepository.findById(2)).thenReturn(Optional.of(inactivo));

        assertThrows(BusinessException.class, () -> pedidoService.crearPedido(request));
    }

    @Test
    void actualizarPedidoNoEntregadoDebeRecalcularYGuardar() {
        Pedido existente = crearPedidoEntidad(1, "RECIBIDO");
        PedidoRequest request = crearPedidoRequest("14:00", "DOBLE_PROTEINA");

        when(pedidoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteActivo));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse resultado = pedidoService.actualizarPedido(1, request);

        assertEquals("14:00", resultado.getHoraRetiro());
        assertEquals("DOBLE_PROTEINA", resultado.getTipoCombinacion());
        assertEquals(5500, resultado.getPrecioTotal());
    }

    @Test
    void actualizarPedidoEntregadoDebeLanzarBusinessException() {
        Pedido entregado = crearPedidoEntidad(1, "ENTREGADO");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(entregado));

        assertThrows(BusinessException.class,
                () -> pedidoService.actualizarPedido(1, crearPedidoRequest("13:00", "ESTANDAR")));
    }

    @Test
    void cambiarEstadoPedidoDebePermitirEnPreparacionListoYEntregado() {
        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse enPrep = pedidoService.cambiarEstadoPedido(1, "EN_PREPARACION");
        assertEquals("EN_PREPARACION", enPrep.getEstado());

        PedidoResponse listo = pedidoService.cambiarEstadoPedido(1, "LISTO");
        assertEquals("LISTO", listo.getEstado());

        PedidoResponse entregado = pedidoService.cambiarEstadoPedido(1, "ENTREGADO");
        assertEquals("ENTREGADO", entregado.getEstado());
    }

    @Test
    void cambiarEstadoPedidoInvalidoDebeLanzarBusinessException() {
        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class, () -> pedidoService.cambiarEstadoPedido(1, "CANCELADO"));
    }

    @Test
    void eliminarPedidoNoEntregadoDebeEliminar() {
        Pedido pedido = crearPedidoEntidad(1, "RECIBIDO");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));

        pedidoService.eliminarPedido(1);

        verify(pedidoRepository).delete(pedido);
    }

    @Test
    void eliminarPedidoEntregadoDebeLanzarBusinessException() {
        Pedido entregado = crearPedidoEntidad(1, "ENTREGADO");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(entregado));

        assertThrows(BusinessException.class, () -> pedidoService.eliminarPedido(1));
    }

}