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

import vet_pokemon.vet_backend.dto.ImagenProductoDTO;
import vet_pokemon.vet_backend.model.ImagenProducto;
import vet_pokemon.vet_backend.model.Producto;
import vet_pokemon.vet_backend.repository.ImagenProductoRepository;

@SpringBootTest
public class ImagenProductoServiceTest {

    @Autowired
    private ImagenProductoService imagenProductoService;

    @MockitoBean
    private ImagenProductoRepository imagenProductoRepository;

    private ImagenProducto createImagenProducto() {
        Producto producto = new Producto();
        producto.setId(1);
        producto.setNombre("Poké-Croquetas");

        ImagenProducto imagen = new ImagenProducto();
        imagen.setId(1);
        imagen.setUrl("https://i.ibb.co/ejemplo/producto.jpg");
        imagen.setProducto(producto);
        return imagen;
    }

    @Test
    public void testListarImagenesProducto() {
        // GIVEN
        when(imagenProductoRepository.findAll()).thenReturn(List.of(createImagenProducto()));

        // WHEN
        List<ImagenProductoDTO> resultado = imagenProductoService.listarImagenesProducto();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("https://i.ibb.co/ejemplo/producto.jpg", resultado.get(0).getUrl());
    }

    @Test
    public void testObtenerImagenProductoPorId_Exitoso() {
        // GIVEN
        when(imagenProductoRepository.findById(1)).thenReturn(Optional.of(createImagenProducto()));

        // WHEN
        ImagenProductoDTO resultado = imagenProductoService.obtenerImagenProductoPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("https://i.ibb.co/ejemplo/producto.jpg", resultado.getUrl());
    }

    @Test
    public void testObtenerImagenProductoPorId_NoEncontrado() {
        // GIVEN
        when(imagenProductoRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            imagenProductoService.obtenerImagenProductoPorId(99);
        });

        assertEquals("Imagen de producto no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testListarPorProducto() {
        // GIVEN
        when(imagenProductoRepository.findByIdProducto(1)).thenReturn(List.of(createImagenProducto()));

        // WHEN
        List<ImagenProductoDTO> resultado = imagenProductoService.listarPorProducto(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testGuardarImagenProducto() {
        // GIVEN
        ImagenProducto imagenInput = createImagenProducto();
        when(imagenProductoRepository.save(any(ImagenProducto.class))).thenReturn(imagenInput);

        // WHEN
        ImagenProductoDTO resultado = imagenProductoService.guardarImagenProducto(imagenInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("https://i.ibb.co/ejemplo/producto.jpg", resultado.getUrl());
    }

    @Test
    public void testActualizarImagenProducto() {
        // GIVEN
        ImagenProducto imagenOriginal = createImagenProducto();
        ImagenProducto nuevosDatos = new ImagenProducto();
        nuevosDatos.setUrl("https://i.ibb.co/ejemplo/producto-nueva.jpg");

        when(imagenProductoRepository.findById(1)).thenReturn(Optional.of(imagenOriginal));
        when(imagenProductoRepository.save(any(ImagenProducto.class))).thenReturn(imagenOriginal);

        // WHEN
        ImagenProductoDTO resultado = imagenProductoService.actualizarImagenProducto(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("https://i.ibb.co/ejemplo/producto-nueva.jpg", resultado.getUrl());
    }

    @Test
    public void testEliminarImagenProducto_Exitoso() {
        // GIVEN
        when(imagenProductoRepository.existsById(1)).thenReturn(true);

        // WHEN
        imagenProductoService.eliminarImagenProducto(1);

        // THEN
        verify(imagenProductoRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarImagenProducto_NoEncontrado() {
        // GIVEN
        when(imagenProductoRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            imagenProductoService.eliminarImagenProducto(99);
        });

        assertEquals("Imagen de producto no encontrada con ID: 99", exception.getMessage());
        verify(imagenProductoRepository, never()).deleteById(any());
    }
}