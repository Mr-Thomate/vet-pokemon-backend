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

import vet_pokemon.vet_backend.dto.EstadoDTO;
import vet_pokemon.vet_backend.model.Estado;
import vet_pokemon.vet_backend.repository.EstadoRepository;

@SpringBootTest
public class EstadoServiceTest {

    @Autowired
    private EstadoService estadoService;

    @MockitoBean
    private EstadoRepository estadoRepository;

    private Estado createEstado() {
        Estado estado = new Estado();
        estado.setId_estado(1);
        estado.setDescripcion("Completada");
        return estado;
    }

    @Test
    public void testListarEstados() {
        // GIVEN
        when(estadoRepository.findAll()).thenReturn(List.of(createEstado()));

        // WHEN
        List<EstadoDTO> resultado = estadoService.listarEstados();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Completada", resultado.get(0).getDescripcion());
    }

    @Test
    public void testObtenerEstadoPorId_Exitoso() {
        // GIVEN
        when(estadoRepository.findById(1)).thenReturn(Optional.of(createEstado()));

        // WHEN
        EstadoDTO resultado = estadoService.obtenerEstadoPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId_estado());
        assertEquals("Completada", resultado.getDescripcion());
    }

    @Test
    public void testObtenerEstadoPorId_NoEncontrado() {
        // GIVEN
        when(estadoRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            estadoService.obtenerEstadoPorId(99);
        });

        // THEN
        assertEquals("Estado no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testBuscarPorDescripcion() {
        // GIVEN
        when(estadoRepository.findByDescripcion("Completada")).thenReturn(List.of(createEstado()));

        // WHEN
        List<EstadoDTO> resultado = estadoService.buscarPorDescripcion("Completada");

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Completada", resultado.get(0).getDescripcion());
    }

    @Test
    public void testGuardarEstado_Exitoso() {
        // GIVEN
        Estado estadoInput = createEstado();
        when(estadoRepository.findByDescripcion("Completada")).thenReturn(Collections.emptyList());
        when(estadoRepository.save(any(Estado.class))).thenReturn(estadoInput);

        // WHEN
        EstadoDTO resultado = estadoService.guardarEstado(estadoInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Completada", resultado.getDescripcion());
    }

    @Test
    public void testGuardarEstado_Duplicado_LanzaExcepcion() {
        // GIVEN
        Estado estadoInput = createEstado();
        when(estadoRepository.findByDescripcion("Completada")).thenReturn(List.of(estadoInput));

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            estadoService.guardarEstado(estadoInput);
        });

        // THEN
        assertEquals("El estado ya se encuentra registrado", exception.getMessage());
        verify(estadoRepository, never()).save(any());
    }

    @Test
    public void testActualizarEstado() {
        // GIVEN
        Estado estadoOriginal = createEstado();
        Estado nuevosDatos = new Estado();
        nuevosDatos.setDescripcion("En preparación");

        when(estadoRepository.findById(1)).thenReturn(Optional.of(estadoOriginal));
        when(estadoRepository.save(any(Estado.class))).thenReturn(estadoOriginal);

        // WHEN
        EstadoDTO resultado = estadoService.actualizarEstado(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("En preparación", resultado.getDescripcion());
    }

    @Test
    public void testEliminarEstado_Exitoso() {
        // GIVEN
        when(estadoRepository.existsById(1)).thenReturn(true);

        // WHEN
        estadoService.eliminarEstado(1);

        // THEN
        verify(estadoRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarEstado_NoEncontrado() {
        // GIVEN
        when(estadoRepository.existsById(99)).thenReturn(false);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            estadoService.eliminarEstado(99);
        });

        // THEN
        assertEquals("Estado no encontrado con ID: 99", exception.getMessage());
        verify(estadoRepository, never()).deleteById(any());
    }
}