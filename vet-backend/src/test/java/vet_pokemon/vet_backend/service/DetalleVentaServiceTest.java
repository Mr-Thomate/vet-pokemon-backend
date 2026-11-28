package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.DetalleVentaDTO;
import vet_pokemon.vet_backend.model.DetalleVenta;
import vet_pokemon.vet_backend.model.Venta;
import vet_pokemon.vet_backend.repository.DetalleVentaRepository;

@SpringBootTest
public class DetalleVentaServiceTest {

    @Autowired
    private DetalleVentaService detalleVentaService;

    @MockitoBean
    private DetalleVentaRepository detalleVentaRepository;

    private DetalleVenta createDetalleVenta() {
        Venta venta = new Venta();
        venta.setId(1);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId_DetalleVenta(1);
        detalle.setDescripcion("2x Poké-Croquetas");
        detalle.setFechaVenta(LocalDate.of(2026, 11, 28));
        detalle.setTotalVenta(25980);
        detalle.setSucursal("Casa Matriz");
        detalle.setVenta(venta);
        return detalle;
    }

    @Test
    public void testListarDetallesVenta() {
        // GIVEN
        when(detalleVentaRepository.findAll()).thenReturn(List.of(createDetalleVenta()));

        // WHEN
        List<DetalleVentaDTO> resultado = detalleVentaService.listarDetallesVenta();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("2x Poké-Croquetas", resultado.get(0).getDescripcion());
        assertEquals("Casa Matriz", resultado.get(0).getSucursal());
    }

    @Test
    public void testObtenerDetalleVentaPorId_Exitoso() {
        // GIVEN
        when(detalleVentaRepository.findById(1)).thenReturn(Optional.of(createDetalleVenta()));

        // WHEN
        DetalleVentaDTO resultado = detalleVentaService.obtenerDetalleVentaPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId_DetalleVenta());
        assertEquals(25980, resultado.getTotalVenta());
    }

    @Test
    public void testObtenerDetalleVentaPorId_NoEncontrado() {
        // GIVEN
        when(detalleVentaRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            detalleVentaService.obtenerDetalleVentaPorId(99);
        });

        // THEN
        assertEquals("Detalle de venta no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testListarPorVenta() {
        // GIVEN
        when(detalleVentaRepository.findByIdVenta(1)).thenReturn(List.of(createDetalleVenta()));

        // WHEN
        List<DetalleVentaDTO> resultado = detalleVentaService.listarPorVenta(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testGuardarDetalleVenta() {
        // GIVEN
        DetalleVenta detalleInput = createDetalleVenta();
        detalleInput.setFechaVenta(null); // Verifica que asigne LocalDate.now()
        when(detalleVentaRepository.save(any(DetalleVenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        DetalleVentaDTO resultado = detalleVentaService.guardarDetalleVenta(detalleInput);

        // THEN
        assertNotNull(resultado);
        assertNotNull(resultado.getFechaVenta());
        assertEquals("2x Poké-Croquetas", resultado.getDescripcion());
    }

    @Test
    public void testActualizarDetalleVenta() {
        // GIVEN
        DetalleVenta detalleOriginal = createDetalleVenta();
        DetalleVenta nuevosDatos = new DetalleVenta();
        nuevosDatos.setDescripcion("3x Poké-Croquetas");
        nuevosDatos.setTotalVenta(38970);
        nuevosDatos.setSucursal("Providencia");

        when(detalleVentaRepository.findById(1)).thenReturn(Optional.of(detalleOriginal));
        when(detalleVentaRepository.save(any(DetalleVenta.class))).thenReturn(detalleOriginal);

        // WHEN
        DetalleVentaDTO resultado = detalleVentaService.actualizarDetalleVenta(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("3x Poké-Croquetas", resultado.getDescripcion());
        assertEquals(38970, resultado.getTotalVenta());
        assertEquals("Providencia", resultado.getSucursal());
    }

    @Test
    public void testEliminarDetalleVenta_Exitoso() {
        // GIVEN
        when(detalleVentaRepository.existsById(1)).thenReturn(true);

        // WHEN
        detalleVentaService.eliminarDetalleVenta(1);

        // THEN
        verify(detalleVentaRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarDetalleVenta_NoEncontrado() {
        // GIVEN
        when(detalleVentaRepository.existsById(99)).thenReturn(false);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            detalleVentaService.eliminarDetalleVenta(99);
        });

        // THEN
        assertEquals("Detalle de venta no encontrado con ID: 99", exception.getMessage());
        verify(detalleVentaRepository, never()).deleteById(any());
    }
}