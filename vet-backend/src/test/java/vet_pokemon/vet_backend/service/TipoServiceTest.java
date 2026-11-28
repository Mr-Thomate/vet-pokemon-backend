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

import vet_pokemon.vet_backend.dto.TipoDTO;
import vet_pokemon.vet_backend.model.Tipo;
import vet_pokemon.vet_backend.repository.TipoRepository;

@SpringBootTest
public class TipoServiceTest {

    @Autowired
    private TipoService tipoService;

    @MockitoBean
    private TipoRepository tipoRepository;

    private Tipo createTipo() {
        Tipo tipo = new Tipo();
        tipo.setId(1);
        tipo.setNombre("Alimento");
        return tipo;
    }

    @Test
    public void testListarTipos() {
        // GIVEN
        when(tipoRepository.findAll()).thenReturn(List.of(createTipo()));

        // WHEN
        List<TipoDTO> resultado = tipoService.listarTipos();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Alimento", resultado.get(0).getNombre());
    }

    @Test
    public void testObtenerTipoPorId_Exitoso() {
        // GIVEN
        when(tipoRepository.findById(1)).thenReturn(Optional.of(createTipo()));

        // WHEN
        TipoDTO resultado = tipoService.obtenerTipoPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Alimento", resultado.getNombre());
    }

    @Test
    public void testObtenerTipoPorId_NoEncontrado() {
        // GIVEN
        when(tipoRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tipoService.obtenerTipoPorId(99);
        });

        assertEquals("Tipo no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardarTipo_Exitoso() {
        // GIVEN
        Tipo tipoInput = createTipo();
        when(tipoRepository.existsByNombreIgnoreCase("Alimento")).thenReturn(false);
        when(tipoRepository.save(any(Tipo.class))).thenReturn(tipoInput);

        // WHEN
        TipoDTO resultado = tipoService.guardarTipo(tipoInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Alimento", resultado.getNombre());
    }

    @Test
    public void testGuardarTipo_Duplicado_LanzaExcepcion() {
        // GIVEN
        Tipo tipoInput = createTipo();
        when(tipoRepository.existsByNombreIgnoreCase("Alimento")).thenReturn(true);

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tipoService.guardarTipo(tipoInput);
        });

        assertEquals("El tipo ya se encuentra registrado", exception.getMessage());
        verify(tipoRepository, never()).save(any());
    }

    @Test
    public void testActualizarTipo() {
        // GIVEN
        Tipo tipoOriginal = createTipo();
        Tipo nuevosDatos = new Tipo();
        nuevosDatos.setNombre("Juguete");

        when(tipoRepository.findById(1)).thenReturn(Optional.of(tipoOriginal));
        when(tipoRepository.save(any(Tipo.class))).thenReturn(tipoOriginal);

        // WHEN
        TipoDTO resultado = tipoService.actualizarTipo(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Juguete", resultado.getNombre());
    }

    @Test
    public void testEliminarTipo_Exitoso() {
        // GIVEN
        when(tipoRepository.existsById(1)).thenReturn(true);

        // WHEN
        tipoService.eliminarTipo(1);

        // THEN
        verify(tipoRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarTipo_NoEncontrado() {
        // GIVEN
        when(tipoRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tipoService.eliminarTipo(99);
        });

        assertEquals("Tipo no encontrado con ID: 99", exception.getMessage());
        verify(tipoRepository, never()).deleteById(any());
    }
}