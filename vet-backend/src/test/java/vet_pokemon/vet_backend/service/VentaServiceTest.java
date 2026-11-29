package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.VentaDTO;
import vet_pokemon.vet_backend.model.Estado;
import vet_pokemon.vet_backend.model.MetodoEnvio;
import vet_pokemon.vet_backend.model.MetodoPago;
import vet_pokemon.vet_backend.model.Usuario;
import vet_pokemon.vet_backend.model.Venta;
import vet_pokemon.vet_backend.repository.VentaRepository;
import vet_pokemon.vet_backend.service.VentaService;

@SpringBootTest
public class VentaServiceTest {

    @Autowired
    private VentaService ventaService;

    @MockitoBean
    private VentaRepository ventaRepository;

    private Venta createVenta() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setPnombre("Matias");
        usuario.setPapellido("Oviedo");

        Estado estado = new Estado();
        estado.setId_estado(1);
        estado.setDescripcion("Completada");

        MetodoPago metodoPago = new MetodoPago();
        metodoPago.setId_MetodoPago(1);
        metodoPago.setNombremetodopago("Débito");

        MetodoEnvio metodoEnvio = new MetodoEnvio();
        metodoEnvio.setId_Envio(1);
        metodoEnvio.setTipoEnvio("Retiro en tienda");

        Venta venta = new Venta();
        venta.setId(1);
        venta.setFecha(LocalDateTime.of(2026, 11, 28, 12, 0));
        venta.setTotal(15000);
        venta.setUsuario(usuario);
        venta.setEstado(estado);
        venta.setMetodoPago(metodoPago);
        venta.setMetodoEnvio(metodoEnvio);
        return venta;
    }

    @Test
    public void testListarVentas() {
        // GIVEN
        when(ventaRepository.findAll()).thenReturn(List.of(createVenta()));

        // WHEN
        List<VentaDTO> resultado = ventaService.listarVentas();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Matias Oviedo", resultado.get(0).getNombreUsuario());
        assertEquals("Completada", resultado.get(0).getNombreEstado());
    }

    @Test
    public void testObtenerVentaPorId_Exitoso() {
        // GIVEN
        when(ventaRepository.findById(1)).thenReturn(Optional.of(createVenta()));

        // WHEN
        VentaDTO resultado = ventaService.obtenerVentaPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals(15000, resultado.getTotal());
    }

    @Test
    public void testObtenerVentaPorId_NoEncontrado() {
        // GIVEN
        when(ventaRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ventaService.obtenerVentaPorId(99);
        });

        assertEquals("Venta no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testListarPorUsuario() {
        // GIVEN
        when(ventaRepository.findByIdUsuario(1)).thenReturn(List.of(createVenta()));

        // WHEN
        List<VentaDTO> resultado = ventaService.listarPorUsuario(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testListarPorEstado() {
        // GIVEN
        when(ventaRepository.findByIdEstado(1)).thenReturn(List.of(createVenta()));

        // WHEN
        List<VentaDTO> resultado = ventaService.listarPorEstado(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testGuardarVenta() {
        // GIVEN
        Venta ventaInput = createVenta();
        ventaInput.setFecha(null); // Verifica que asigne LocalDateTime.now()
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        VentaDTO resultado = ventaService.guardarVenta(ventaInput);

        // THEN
        assertNotNull(resultado);
        assertNotNull(resultado.getFecha());
        assertEquals(15000, resultado.getTotal());
    }

    @Test
    public void testActualizarVenta() {
        // GIVEN
        Venta ventaOriginal = createVenta();
        Venta nuevosDatos = new Venta();
        nuevosDatos.setTotal(25000);

        when(ventaRepository.findById(1)).thenReturn(Optional.of(ventaOriginal));
        when(ventaRepository.save(any(Venta.class))).thenReturn(ventaOriginal);

        // WHEN
        VentaDTO resultado = ventaService.actualizarVenta(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals(25000, resultado.getTotal());
    }

    @Test
    public void testEliminarVenta_Exitoso() {
        // GIVEN
        when(ventaRepository.existsById(1)).thenReturn(true);

        // WHEN
        ventaService.eliminarVenta(1);

        // THEN
        verify(ventaRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarVenta_NoEncontrado() {
        // GIVEN
        when(ventaRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ventaService.eliminarVenta(99);
        });

        assertEquals("Venta no encontrada con ID: 99", exception.getMessage());
        verify(ventaRepository, never()).deleteById(any());
    }
}