package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.MetodoPagoDTO;
import vet_pokemon.vet_backend.model.MetodoPago;
import vet_pokemon.vet_backend.repository.MetodoPagoRepository;

@SpringBootTest
public class MetodoPagoServiceTest {

    @Autowired
    private MetodoPagoService metodoPagoService;

    @MockitoBean
    private MetodoPagoRepository metodoPagoRepository;

    private MetodoPago createMetodoPago() {
        MetodoPago metodo = new MetodoPago();
        metodo.setId_MetodoPago(1);
        metodo.setNombremetodopago("Débito");
        metodo.setDescripcion("Pago con tarjeta de débito");
        metodo.setMonto_total(15000);
        return metodo;
    }

    @Test
    public void testListarMetodosPago() {
        // GIVEN
        when(metodoPagoRepository.findAll()).thenReturn(List.of(createMetodoPago()));

        // WHEN
        List<MetodoPagoDTO> resultado = metodoPagoService.listarMetodosPago();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Débito", resultado.get(0).getNombremetodopago());
    }

    @Test
    public void testObtenerMetodoPagoPorId_Exitoso() {
        // GIVEN
        when(metodoPagoRepository.findById(1)).thenReturn(Optional.of(createMetodoPago()));

        // WHEN
        MetodoPagoDTO resultado = metodoPagoService.obtenerMetodoPagoPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId_MetodoPago());
        assertEquals("Débito", resultado.getNombremetodopago());
    }

    @Test
    public void testObtenerMetodoPagoPorId_NoEncontrado() {
        // GIVEN
        when(metodoPagoRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoPagoService.obtenerMetodoPagoPorId(99);
        });

        assertEquals("Metodo de pago no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testBuscarPorNombre() {
        // GIVEN
        when(metodoPagoRepository.findByNombre("Débito")).thenReturn(List.of(createMetodoPago()));

        // WHEN
        List<MetodoPagoDTO> resultado = metodoPagoService.buscarPorNombre("Débito");

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Débito", resultado.get(0).getNombremetodopago());
    }

    @Test
    public void testGuardarMetodoPago_Exitoso() {
        // GIVEN
        MetodoPago metodoInput = createMetodoPago();
        when(metodoPagoRepository.findByNombre("Débito")).thenReturn(Collections.emptyList());
        when(metodoPagoRepository.save(any(MetodoPago.class))).thenReturn(metodoInput);

        // WHEN
        MetodoPagoDTO resultado = metodoPagoService.guardarMetodoPago(metodoInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Débito", resultado.getNombremetodopago());
    }

    @Test
    public void testGuardarMetodoPago_Duplicado_LanzaExcepcion() {
        // GIVEN
        MetodoPago metodoInput = createMetodoPago();
        when(metodoPagoRepository.findByNombre("Débito")).thenReturn(List.of(metodoInput));

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoPagoService.guardarMetodoPago(metodoInput);
        });

        assertEquals("El metodo de pago ya se encuentra registrado", exception.getMessage());
        verify(metodoPagoRepository, never()).save(any());
    }
    //avanzar mañana en la tarde

    @Test
    public void testActualizarMetodoPago() {
        // GIVEN
        MetodoPago metodoOriginal = createMetodoPago();
        MetodoPago nuevosDatos = new MetodoPago();
        nuevosDatos.setNombremetodopago("Crédito");
        nuevosDatos.setDescripcion("Pago con tarjeta de crédito");
        nuevosDatos.setMonto_total(20000);

        when(metodoPagoRepository.findById(1)).thenReturn(Optional.of(metodoOriginal));
        when(metodoPagoRepository.save(any(MetodoPago.class))).thenReturn(metodoOriginal);

        // WHEN
        MetodoPagoDTO resultado = metodoPagoService.actualizarMetodoPago(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Crédito", resultado.getNombremetodopago());
        assertEquals(20000, resultado.getMonto_total());
    }

    @Test
    public void testEliminarMetodoPago_Exitoso() {
        // GIVEN
        when(metodoPagoRepository.existsById(1)).thenReturn(true);

        // WHEN
        metodoPagoService.eliminarMetodoPago(1);

        // THEN
        verify(metodoPagoRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarMetodoPago_NoEncontrado() {
        // GIVEN
        when(metodoPagoRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoPagoService.eliminarMetodoPago(99);
        });

        assertEquals("Metodo de pago no encontrado con ID: 99", exception.getMessage());
        verify(metodoPagoRepository, never()).deleteById(any());
    }
}