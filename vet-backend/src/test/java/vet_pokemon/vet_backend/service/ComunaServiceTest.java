package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.ComunaDTO;
import vet_pokemon.vet_backend.model.Comuna;
import vet_pokemon.vet_backend.model.Region;
import vet_pokemon.vet_backend.repository.ComunaRepository;

@SpringBootTest
public class ComunaServiceTest {

    @Autowired
    private ComunaService comunaService;

    @MockitoBean
    private ComunaRepository comunaRepository;

    private Comuna createComuna() {
        Region region = new Region();
        region.setId(1);
        region.setNombreRegion("Metropolitana");

        Comuna comuna = new Comuna();
        comuna.setId(1);
        comuna.setNombreComuna("Providencia");
        comuna.setRegion(region);
        return comuna;
    }

    @Test
    public void testListarComunas() {
        // GIVEN
        when(comunaRepository.findAll()).thenReturn(List.of(createComuna()));

        // WHEN
        List<ComunaDTO> resultado = comunaService.listarComunas();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Providencia", resultado.get(0).getNombrecomuna());
        assertEquals("Metropolitana", resultado.get(0).getNombreRegion());
    }

    @Test
    public void testObtenerComunaPorId_Exitoso() {
        // GIVEN
        when(comunaRepository.findById(1)).thenReturn(Optional.of(createComuna()));

        // WHEN
        ComunaDTO resultado = comunaService.obtenerComunaPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Providencia", resultado.getNombrecomuna());
    }

    @Test
    public void testObtenerComunaPorId_NoEncontrado() {
        // GIVEN
        when(comunaRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            comunaService.obtenerComunaPorId(99);
        });

        // THEN
        assertEquals("Comuna no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testListarPorRegion() {
        // GIVEN
        when(comunaRepository.findByIdRegion(1)).thenReturn(List.of(createComuna()));

        // WHEN
        List<ComunaDTO> resultado = comunaService.listarPorRegion(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testGuardarComuna() {
        // GIVEN
        Comuna comunaInput = createComuna();
        when(comunaRepository.save(any(Comuna.class))).thenReturn(comunaInput);

        // WHEN
        ComunaDTO resultado = comunaService.guardarComuna(comunaInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Providencia", resultado.getNombrecomuna());
    }

    @Test
    public void testActualizarComuna() {
        // GIVEN
        Comuna comunaOriginal = createComuna();
        Comuna nuevosDatos = new Comuna();
        nuevosDatos.setNombreComuna("Las Condes");

        when(comunaRepository.findById(1)).thenReturn(Optional.of(comunaOriginal));
        when(comunaRepository.save(any(Comuna.class))).thenReturn(comunaOriginal);

        // WHEN
        ComunaDTO resultado = comunaService.actualizarComuna(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Las Condes", resultado.getNombrecomuna());
    }

    @Test
    public void testEliminarComuna_Exitoso() {
        // GIVEN
        when(comunaRepository.existsById(1)).thenReturn(true);

        // WHEN
        comunaService.eliminarComuna(1);

        // THEN
        verify(comunaRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarComuna_NoEncontrado() {
        // GIVEN
        when(comunaRepository.existsById(99)).thenReturn(false);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            comunaService.eliminarComuna(99);
        });

        // THEN
        assertEquals("Comuna no encontrada con ID: 99", exception.getMessage());
        verify(comunaRepository, never()).deleteById(any());
    }
}