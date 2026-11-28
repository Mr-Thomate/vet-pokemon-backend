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

import vet_pokemon.vet_backend.dto.CategoriaDTO;
import vet_pokemon.vet_backend.model.Categoria;
import vet_pokemon.vet_backend.repository.CategoriaRepository;

@SpringBootTest
public class CategoriaServiceTest {

    @Autowired
    private CategoriaService categoriaService;

    @MockitoBean
    private CategoriaRepository categoriaRepository;

    private Categoria createCategoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1);
        categoria.setNombre("Perros");
        return categoria;
    }

    @Test
    public void testListarCategorias() {
        // GIVEN
        when(categoriaRepository.findAll()).thenReturn(List.of(createCategoria()));

        // WHEN
        List<CategoriaDTO> resultado = categoriaService.listarCategorias();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Perros", resultado.get(0).getNombrecategoria());
    }

    @Test
    public void testObtenerCategoriaPorId_Exitoso() {
        // GIVEN
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(createCategoria()));

        // WHEN
        CategoriaDTO resultado = categoriaService.obtenerCategoriaPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Perros", resultado.getNombrecategoria());
    }

    @Test
    public void testObtenerCategoriaPorId_NoEncontrado() {
        // GIVEN
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoriaService.obtenerCategoriaPorId(99);
        });

        // THEN
        assertEquals("Categoria no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardarCategoria_Exitoso() {
        // GIVEN
        Categoria categoriaInput = createCategoria();
        when(categoriaRepository.existsByNombreIgnoreCase("Perros")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaInput);

        // WHEN
        CategoriaDTO resultado = categoriaService.guardarCategoria(categoriaInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Perros", resultado.getNombrecategoria());
    }

    @Test
    public void testGuardarCategoria_Duplicada_LanzaExcepcion() {
        // GIVEN
        Categoria categoriaInput = createCategoria();
        when(categoriaRepository.existsByNombreIgnoreCase("Perros")).thenReturn(true);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoriaService.guardarCategoria(categoriaInput);
        });

        // THEN
        assertEquals("La categoria ya se encuentra registrada", exception.getMessage());
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    public void testActualizarCategoria() {
        // GIVEN
        Categoria categoriaOriginal = createCategoria();
        Categoria nuevosDatos = new Categoria();
        nuevosDatos.setNombre("Gatos");

        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoriaOriginal));
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaOriginal);

        // WHEN
        CategoriaDTO resultado = categoriaService.actualizarCategoria(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Gatos", resultado.getNombrecategoria());
    }

    @Test
    public void testEliminarCategoria_Exitoso() {
        // GIVEN
        when(categoriaRepository.existsById(1)).thenReturn(true);

        // WHEN
        categoriaService.eliminarCategoria(1);

        // THEN
        verify(categoriaRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarCategoria_NoEncontrado() {
        // GIVEN
        when(categoriaRepository.existsById(99)).thenReturn(false);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoriaService.eliminarCategoria(99);
        });

        // THEN
        assertEquals("Categoria no encontrada con ID: 99", exception.getMessage());
        verify(categoriaRepository, never()).deleteById(any());
    }
}