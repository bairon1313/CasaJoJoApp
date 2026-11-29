package com.casajojo.pedido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.casajojo.pedido.dto.request.ClienteRequest;
import com.casajojo.pedido.dto.response.ClienteResponse;
import com.casajojo.pedido.entity.Cliente;
import com.casajojo.pedido.exception.BusinessException;
import com.casajojo.pedido.exception.ResourceConflictException;
import com.casajojo.pedido.exception.ResourceNotFoundException;
import com.casajojo.pedido.mapper.ClienteMapper;
import com.casajojo.pedido.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    private ClienteMapper clienteMapper;
    private ClienteService clienteService;

    private static final String TELEFONO = "+56912345678";
    private static final String OTRO_TELEFONO = "+56987654321";

    @BeforeEach
    void setUp() {
        clienteMapper = new ClienteMapper();
        clienteService = new ClienteService(
                clienteRepository, clienteMapper);
    }

    // =============================================
    // DATOS DE PRUEBA
    // =============================================

    private Cliente crearClientePrueba(boolean activo) {

        return new Cliente(
                1,
                "Juan Pérez",
                TELEFONO,
                activo);
    }

    private ClienteRequest crearRequest(
            String nombre, String telefono, boolean activo) {

        return new ClienteRequest(
                nombre,
                telefono,
                activo);
    }

    // =============================================
    // LISTADO DE CLIENTES
    // =============================================

    @Test
    void listarClientesDebeRetornarLista() {

        Cliente activo = crearClientePrueba(true);

        Cliente inactivo = new Cliente(
                2, "María González", OTRO_TELEFONO, false);

        when(clienteRepository.findAll())
                .thenReturn(List.of(activo, inactivo));

        List<ClienteResponse> resultado = clienteService.listarClientes();

        assertEquals(2, resultado.size());
        assertEquals("Juan Pérez", resultado.get(0).getNombre());
        assertTrue(resultado.get(0).isActivo());
        assertFalse(resultado.get(1).isActivo());

        verify(clienteRepository).findAll();
    }

    @Test
    void listarClientesSinRegistrosDebeRetornarListaVacia() {

        when(clienteRepository.findAll())
                .thenReturn(List.of());

        List<ClienteResponse> resultado = clienteService.listarClientes();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listarClientesActivosDebeRetornarSoloActivos() {

        Cliente cliente = crearClientePrueba(true);

        when(clienteRepository.findByActivoTrue())
                .thenReturn(List.of(cliente));

        List<ClienteResponse> resultado = clienteService.listarClientesActivos();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).isActivo());

        verify(clienteRepository).findByActivoTrue();
    }

    // =============================================
    // BUSQUEDA POR ID
    // =============================================

    @Test
    void buscarClientePorIdDebeRetornarCliente() {

        Cliente cliente = crearClientePrueba(true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(cliente));

        ClienteResponse resultado = clienteService.buscarClientePorId(1);

        assertEquals(1, resultado.getIdCliente());
        assertEquals("Juan Pérez", resultado.getNombre());
        assertEquals(TELEFONO, resultado.getTelefono());
        assertTrue(resultado.isActivo());
    }

    @Test
    void buscarClientePorIdInexistenteDebeLanzarNotFound() {

        when(clienteRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> clienteService.buscarClientePorId(99));
    }

    // =============================================
    // BUSQUEDA POR TELEFONO
    // =============================================

    @Test
    void buscarClientePorTelefonoInternacionalDebeRetornarCliente() {

        Cliente cliente = crearClientePrueba(true);

        when(clienteRepository.findByTelefono(TELEFONO))
                .thenReturn(Optional.of(cliente));

        ClienteResponse resultado = clienteService.buscarClientePorTelefono(TELEFONO);

        assertEquals("Juan Pérez", resultado.getNombre());
        assertEquals(TELEFONO, resultado.getTelefono());

        verify(clienteRepository).findByTelefono(TELEFONO);
    }

    @Test
    void buscarClientePorTelefonoNacionalDebeNormalizar() {

        Cliente cliente = crearClientePrueba(true);

        when(clienteRepository.findByTelefono(TELEFONO))
                .thenReturn(Optional.of(cliente));

        ClienteResponse resultado = clienteService.buscarClientePorTelefono("912345678");

        assertEquals(TELEFONO, resultado.getTelefono());

        verify(clienteRepository).findByTelefono(TELEFONO);
    }

    @Test
    void buscarClientePorTelefonoInexistenteDebeLanzarNotFound() {

        when(clienteRepository.findByTelefono(TELEFONO))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> clienteService.buscarClientePorTelefono(TELEFONO));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "12345678",
            "+5691234",
            "812345678",
            "9123456789",
            "+54912345678",
            "abcdefghi"
    })
    void buscarClienteConTelefonoInvalidoDebeLanzarBusinessException(
            String telefono) {

        assertThrows(
                BusinessException.class,
                () -> clienteService.buscarClientePorTelefono(telefono));

        verifyNoInteractions(clienteRepository);
    }

    // =============================================
    // BUSQUEDA POR NOMBRE
    // =============================================

    @Test
    void buscarClientesPorNombreDebeRetornarCoincidencias() {

        Cliente cliente = crearClientePrueba(true);

        when(clienteRepository
                .findByNombreContainingIgnoreCase("Juan"))
                .thenReturn(List.of(cliente));

        List<ClienteResponse> resultado = clienteService.buscarClientesPorNombre("  Juan  ");

        assertEquals(1, resultado.size());
        assertEquals("Juan Pérez", resultado.get(0).getNombre());

        verify(clienteRepository)
                .findByNombreContainingIgnoreCase("Juan");
    }

    @Test
    void buscarClientesPorNombreSinCoincidenciasDebeRetornarListaVacia() {

        when(clienteRepository
                .findByNombreContainingIgnoreCase("Pedro"))
                .thenReturn(List.of());

        List<ClienteResponse> resultado = clienteService.buscarClientesPorNombre("Pedro");

        assertTrue(resultado.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    void buscarClientesConNombreVacioDebeLanzarBusinessException(
            String nombre) {

        assertThrows(
                BusinessException.class,
                () -> clienteService.buscarClientesPorNombre(nombre));

        verifyNoInteractions(clienteRepository);
    }

    // =============================================
    // CREACION DE CLIENTES
    // =============================================

    @Test
    void crearClienteValidoDebeGuardarYRetornar() {

        ClienteRequest request = crearRequest(
                "María González", OTRO_TELEFONO, true);

        when(clienteRepository.existsByTelefono(OTRO_TELEFONO))
                .thenReturn(false);

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> {
                    Cliente guardado = inv.getArgument(0);
                    guardado.setIdCliente(2);
                    return guardado;
                });

        ClienteResponse resultado = clienteService.crearCliente(request);

        assertEquals(2, resultado.getIdCliente());
        assertEquals("María González", resultado.getNombre());
        assertEquals(OTRO_TELEFONO, resultado.getTelefono());
        assertTrue(resultado.isActivo());

        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void crearClienteConTelefonoNacionalDebeGuardarNormalizado() {

        ClienteRequest request = crearRequest(
                "Juan Pérez", "912345678", true);

        when(clienteRepository.existsByTelefono(TELEFONO))
                .thenReturn(false);

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.crearCliente(request);

        assertEquals(TELEFONO, resultado.getTelefono());

        verify(clienteRepository).existsByTelefono(TELEFONO);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "+56912345678",
            "912345678"
    })
    void crearClienteConTelefonoDuplicadoDebeLanzarConflict(
            String telefono) {

        ClienteRequest request = crearRequest(
                "Juan Pérez", telefono, true);

        when(clienteRepository.existsByTelefono(TELEFONO))
                .thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> clienteService.crearCliente(request));

        verify(clienteRepository).existsByTelefono(TELEFONO);
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void crearClienteConTelefonoInvalidoDebeLanzarBusinessException() {

        ClienteRequest request = crearRequest(
                "Juan Pérez", "12345678", true);

        assertThrows(
                BusinessException.class,
                () -> clienteService.crearCliente(request));

        verifyNoInteractions(clienteRepository);
    }

    // =============================================
    // INGRESO Y REGISTRO DE CLIENTES
    // =============================================

    @Test
    void ingresarClienteExistenteDebeConservarSusDatos() {

        Cliente existente = crearClientePrueba(true);

        ClienteRequest request = crearRequest(
                "Juan Nuevo", TELEFONO, false);

        when(clienteRepository.findByTelefono(TELEFONO))
                .thenReturn(Optional.of(existente));

        ClienteResponse resultado = clienteService.ingresarORegistrarCliente(request);

        assertEquals(1, resultado.getIdCliente());
        assertEquals("Juan Pérez", resultado.getNombre());
        assertEquals(TELEFONO, resultado.getTelefono());
        assertTrue(resultado.isActivo());

        // El ingreso no debe modificar ni guardar el cliente.
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void ingresarClienteInactivoDebeLanzarBusinessException() {

        Cliente existente = crearClientePrueba(false);

        ClienteRequest request = crearRequest(
                "Juan Pérez", TELEFONO, true);

        when(clienteRepository.findByTelefono(TELEFONO))
                .thenReturn(Optional.of(existente));

        assertThrows(
                BusinessException.class,
                () -> clienteService.ingresarORegistrarCliente(request));

        assertFalse(existente.isActivo());

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void ingresarClienteNuevoDebeRegistrarloComoActivo() {

        ClienteRequest request = crearRequest(
                "Pedro Soto", "987654321", false);

        when(clienteRepository.findByTelefono(OTRO_TELEFONO))
                .thenReturn(Optional.empty());

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> {
                    Cliente guardado = inv.getArgument(0);
                    guardado.setIdCliente(5);
                    return guardado;
                });

        ClienteResponse resultado = clienteService.ingresarORegistrarCliente(request);

        assertEquals(5, resultado.getIdCliente());
        assertEquals("Pedro Soto", resultado.getNombre());
        assertEquals(OTRO_TELEFONO, resultado.getTelefono());
        assertTrue(resultado.isActivo());

        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void ingresarClienteConTelefonoInvalidoDebeLanzarBusinessException() {

        ClienteRequest request = crearRequest(
                "Pedro Soto", "12345678", true);

        assertThrows(
                BusinessException.class,
                () -> clienteService.ingresarORegistrarCliente(request));

        verifyNoInteractions(clienteRepository);
    }

    // =============================================
    // ACTUALIZACION DE CLIENTES
    // =============================================

    @Test
    void actualizarClienteDebeModificarDatosYConservarEstado() {

        Cliente existente = crearClientePrueba(true);

        ClienteRequest request = crearRequest(
                "Juan Actualizado", "987654321", false);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.existsByTelefono(OTRO_TELEFONO))
                .thenReturn(false);

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.actualizarCliente(1, request);

        assertEquals(1, resultado.getIdCliente());
        assertEquals("Juan Actualizado", resultado.getNombre());
        assertEquals(OTRO_TELEFONO, resultado.getTelefono());
        assertTrue(resultado.isActivo());

        verify(clienteRepository).save(existente);
    }

    @Test
    void actualizarClienteInactivoNoDebeReactivarlo() {

        Cliente existente = crearClientePrueba(false);

        ClienteRequest request = crearRequest(
                "Juan Actualizado", TELEFONO, true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.actualizarCliente(1, request);

        assertEquals("Juan Actualizado", resultado.getNombre());
        assertFalse(resultado.isActivo());
    }

    @Test
    void actualizarClienteConMismoTelefonoNoDebeBuscarDuplicados() {

        Cliente existente = crearClientePrueba(true);

        ClienteRequest request = crearRequest(
                "Juan Actualizado", "912345678", true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.actualizarCliente(1, request);

        assertEquals(TELEFONO, resultado.getTelefono());

        verify(clienteRepository, never())
                .existsByTelefono(any(String.class));
    }

    @Test
    void actualizarClienteConTelefonoDeOtroDebeLanzarConflict() {

        Cliente existente = crearClientePrueba(true);

        ClienteRequest request = crearRequest(
                "Juan Pérez", OTRO_TELEFONO, true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.existsByTelefono(OTRO_TELEFONO))
                .thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> clienteService.actualizarCliente(1, request));

        assertEquals(TELEFONO, existente.getTelefono());

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizarClienteInexistenteDebeLanzarNotFound() {

        ClienteRequest request = crearRequest(
                "Juan Pérez", TELEFONO, true);

        when(clienteRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> clienteService.actualizarCliente(99, request));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizarClienteConTelefonoInvalidoDebeLanzarBusinessException() {

        Cliente existente = crearClientePrueba(true);

        ClienteRequest request = crearRequest(
                "Juan Pérez", "12345678", true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        assertThrows(
                BusinessException.class,
                () -> clienteService.actualizarCliente(1, request));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    // =============================================
    // CAMBIO DE ESTADO
    // =============================================

    @Test
    void cambiarEstadoClienteDebeDesactivarlo() {

        Cliente existente = crearClientePrueba(true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.cambiarEstadoCliente(1, false);

        assertFalse(resultado.isActivo());

        verify(clienteRepository).save(existente);
    }

    @Test
    void cambiarEstadoClienteDebeReactivarlo() {

        Cliente existente = crearClientePrueba(false);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse resultado = clienteService.cambiarEstadoCliente(1, true);

        assertTrue(resultado.isActivo());

        verify(clienteRepository).save(existente);
    }

    @Test
    void cambiarEstadoClienteInexistenteDebeLanzarNotFound() {

        when(clienteRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> clienteService.cambiarEstadoCliente(99, false));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    // =============================================
    // ELIMINACION LOGICA
    // =============================================

    @Test
    void eliminarClienteDebeDesactivarLogicamente() {

        Cliente existente = crearClientePrueba(true);

        when(clienteRepository.findById(1))
                .thenReturn(Optional.of(existente));

        clienteService.eliminarCliente(1);

        assertFalse(existente.isActivo());

        verify(clienteRepository).save(existente);

        // Comprueba que no exista una eliminacion fisica.
        verify(clienteRepository, never()).delete(any(Cliente.class));
    }

    @Test
    void eliminarClienteInexistenteDebeLanzarNotFound() {

        when(clienteRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> clienteService.eliminarCliente(99));

        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(clienteRepository, never()).delete(any(Cliente.class));
    }

}