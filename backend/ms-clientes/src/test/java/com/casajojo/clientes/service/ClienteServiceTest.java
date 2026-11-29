package com.casajojo.clientes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.casajojo.clientes.dto.request.ClienteRequest;
import com.casajojo.clientes.dto.response.ClienteResponse;
import com.casajojo.clientes.entity.Cliente;
import com.casajojo.clientes.exception.BusinessException;
import com.casajojo.clientes.exception.ResourceConflictException;
import com.casajojo.clientes.exception.ResourceNotFoundException;
import com.casajojo.clientes.mapper.ClienteMapper;
import com.casajojo.clientes.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    private ClienteMapper clienteMapper;
    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        clienteMapper = new ClienteMapper();
        clienteService = new ClienteService(clienteRepository, clienteMapper);
    }

    @Test
    void listarClientesDebeRetornarLista() {
        Cliente cliente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));

        List<ClienteResponse> resultado = clienteService.listarClientes();

        assertEquals(1, resultado.size());
        assertEquals("Juan Pérez", resultado.get(0).getNombre());
    }

    @Test
    void listarClientesActivosDebeRetornarSoloActivos() {
        Cliente cliente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findByActivoTrue()).thenReturn(List.of(cliente));

        List<ClienteResponse> resultado = clienteService.listarClientesActivos();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).isActivo());
    }

    @Test
    void buscarClientePorIdDebeRetornarCliente() {
        Cliente cliente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));

        ClienteResponse resultado = clienteService.buscarClientePorId(1);

        assertEquals(1, resultado.getIdCliente());
        assertEquals("12345678", resultado.getTelefono());
    }

    @Test
    void buscarClientePorIdInexistenteDebeLanzarNotFound() {
        when(clienteRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> clienteService.buscarClientePorId(99));
    }

    @Test
    void buscarClientePorTelefonoDebeRetornarCliente() {
        Cliente cliente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findByTelefono("12345678")).thenReturn(Optional.of(cliente));

        ClienteResponse resultado = clienteService.buscarClientePorTelefono("12345678");

        assertEquals("Juan Pérez", resultado.getNombre());
    }

    @Test
    void buscarClientesPorNombreDebeRetornarCoincidencias() {
        Cliente cliente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findByNombreContainingIgnoreCase("Juan")).thenReturn(List.of(cliente));

        List<ClienteResponse> resultado = clienteService.buscarClientesPorNombre("Juan");

        assertEquals(1, resultado.size());
    }

    @Test
    void crearClienteValidoDebeGuardarYRetornar() {
        ClienteRequest request = new ClienteRequest("María González", "87654321", true, "Constructora Pacífico", true);
        when(clienteRepository.existsByTelefono("87654321")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente guardado = inv.getArgument(0);
            guardado.setIdCliente(2);
            return guardado;
        });

        ClienteResponse resultado = clienteService.crearCliente(request);

        assertEquals(2, resultado.getIdCliente());
        assertTrue(resultado.isEsPerfilEmpresa());
        assertEquals("Constructora Pacífico", resultado.getNombreEmpresa());
    }

    @Test
    void crearClienteConTelefonoDuplicadoDebeLanzarConflict() {
        ClienteRequest request = new ClienteRequest("Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.existsByTelefono("12345678")).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> clienteService.crearCliente(request));
    }

    @Test
    void crearClienteEmpresaSinNombreDebeLanzarBusinessException() {
        ClienteRequest request = new ClienteRequest("María González", "87654321", true, "   ", true);

        assertThrows(BusinessException.class, () -> clienteService.crearCliente(request));
    }

    @Test
    void ingresarORegistrarClienteExistenteDebeActualizarYReactivar() {
        Cliente existente = new Cliente(1, "Juan Antiguo", "12345678", false, "", false);
        ClienteRequest request = new ClienteRequest("Juan Nuevo", "12345678", false, "", true);

        when(clienteRepository.findByTelefono("12345678")).thenReturn(Optional.of(existente));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.ingresarORegistrarCliente(request);

        assertEquals(1, resultado.getIdCliente());
        assertEquals("Juan Nuevo", resultado.getNombre());
        assertTrue(resultado.isActivo());
    }

    @Test
    void ingresarORegistrarClienteNuevoDebeCrear() {
        ClienteRequest request = new ClienteRequest("Pedro Soto", "55556666", false, "", true);

        when(clienteRepository.findByTelefono("55556666")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setIdCliente(5);
            return c;
        });

        ClienteResponse resultado = clienteService.ingresarORegistrarCliente(request);

        assertEquals(5, resultado.getIdCliente());
        assertEquals("Pedro Soto", resultado.getNombre());
    }

    @Test
    void actualizarClienteDebeModificarDatos() {
        Cliente existente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        ClienteRequest request = new ClienteRequest("Juan Actualizado", "99998888", true, "Duoc UC", true);

        when(clienteRepository.findById(1)).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByTelefono("99998888")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.actualizarCliente(1, request);

        assertEquals("Juan Actualizado", resultado.getNombre());
        assertEquals("99998888", resultado.getTelefono());
        assertEquals("Duoc UC", resultado.getNombreEmpresa());
    }

    @Test
    void actualizarClienteConTelefonoDeOtroDebeLanzarConflict() {
        Cliente existente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        ClienteRequest request = new ClienteRequest("Juan Pérez", "87654321", false, "", true);

        when(clienteRepository.findById(1)).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByTelefono("87654321")).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> clienteService.actualizarCliente(1, request));
    }

    @Test
    void cambiarEstadoClienteDebeActualizarActivo() {
        Cliente existente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.cambiarEstadoCliente(1, false);

        assertFalse(resultado.isActivo());
    }

    @Test
    void eliminarClienteDebeDesactivarLogicamente() {
        Cliente existente = new Cliente(1, "Juan Pérez", "12345678", false, "", true);
        when(clienteRepository.findById(1)).thenReturn(Optional.of(existente));

        clienteService.eliminarCliente(1);

        assertFalse(existente.isActivo());
        verify(clienteRepository).save(existente);
    }

}