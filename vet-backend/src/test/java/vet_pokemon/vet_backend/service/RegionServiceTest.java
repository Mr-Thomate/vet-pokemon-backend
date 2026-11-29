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

import vet_pokemon.vet_backend.dto.RegionDTO;
import vet_pokemon.vet_backend.model.Region;
import vet_pokemon.vet_backend.repository.RegionRepository;

@SpringBootTest
public class RegionServiceTest {

    @Autowired
    private RegionService regionService;

    @MockitoBean
    private RegionRepository regionRepository;

    private Region createRegion() {
        Region region = new Region();
        region.setId(1);
        region.setNombreRegion("Metropolitana");
        return region;
    }

    @Test
    public void testListarRegiones() {
        // GIVEN
        when(regionRepository.findAll()).thenReturn(List.of(createRegion()));

        // WHEN
        List<RegionDTO> resultado = regionService.listarRegiones();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Metropolitana", resultado.get(0).getNombreregion());
    }

    @Test
    public void testObtenerRegionPorId_Exitoso() {
        // GIVEN
        when(regionRepository.findById(1)).thenReturn(Optional.of(createRegion()));

        // WHEN
        RegionDTO resultado = regionService.obtenerRegionPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Metropolitana", resultado.getNombreregion());
    }

    @Test
    public void testObtenerRegionPorId_NoEncontrado() {
        // GIVEN
        when(regionRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN  yy THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            regionService.obtenerRegionPorId(99);
        });

        assertEquals("Region no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardarRegion_Exitoso() {
        // GIVEN
        Region regionInput = createRegion();
        when(regionRepository.existsByNombreRegionIgnoreCase("Metropolitana")).thenReturn(false);
        when(regionRepository.save(any(Region.class))).thenReturn(regionInput);

        // WHEN
        RegionDTO resultado = regionService.guardarRegion(regionInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Metropolitana", resultado.getNombreregion());
    }

    @Test
    public void testGuardarRegion_Duplicada_LanzaExcepcion() {
        // GIVEN
        Region regionInput = createRegion();
        when(regionRepository.existsByNombreRegionIgnoreCase("Metropolitana")).thenReturn(true);

        // WHENTHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            regionService.guardarRegion(regionInput);
        });

        assertEquals("La region ya se encuentra registrada", exception.getMessage());
        verify(regionRepository, never()).save(any());
    }

    @Test
    public void testActualizarRegion() {
        // GIVEN
        Region regionOriginal = createRegion();
        Region nuevosDatos = new Region();
        nuevosDatos.setNombreRegion("Valparaíso");

        when(regionRepository.findById(1)).thenReturn(Optional.of(regionOriginal));
        when(regionRepository.save(any(Region.class))).thenReturn(regionOriginal);

        // WHEN
        RegionDTO resultado = regionService.actualizarRegion(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Valparaíso", resultado.getNombreregion());
    }

    @Test
    public void testEliminarRegion_Exitoso() {
        // GIVEN
        when(regionRepository.existsById(1)).thenReturn(true);

        // WHEN
        regionService.eliminarRegion(1);

        // THEN
        verify(regionRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarRegion_NoEncontrado() {
        // GIVEN
        when(regionRepository.existsById(99)).thenReturn(false);

        // WHEN  THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            regionService.eliminarRegion(99);
        });

        assertEquals("Region no encontrada con ID: 99", exception.getMessage());
        verify(regionRepository, never()).deleteById(any());
    }
}