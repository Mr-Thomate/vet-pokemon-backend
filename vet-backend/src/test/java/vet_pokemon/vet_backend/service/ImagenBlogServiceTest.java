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

import vet_pokemon.vet_backend.dto.ImagenBlogDTO;
import vet_pokemon.vet_backend.model.Blog;
import vet_pokemon.vet_backend.model.ImagenBlog;
import vet_pokemon.vet_backend.repository.ImagenBlogRepository;

@SpringBootTest
public class ImagenBlogServiceTest {

    @Autowired
    private ImagenBlogService imagenBlogService;

    @MockitoBean
    private ImagenBlogRepository imagenBlogRepository;

    private ImagenBlog createImagenBlog() {
        Blog blog = new Blog();
        blog.setId(1);

        ImagenBlog imagen = new ImagenBlog();
        imagen.setId(1);
        imagen.setUrl("https://i.ibb.co/ejemplo/blog.jpg");
        imagen.setBlog(blog);
        return imagen;
    }

    @Test
    public void testListarImagenesBlog() {
        // GIVEN
        when(imagenBlogRepository.findAll()).thenReturn(List.of(createImagenBlog()));

        // WHEN
        List<ImagenBlogDTO> resultado = imagenBlogService.listarImagenesBlog();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("https://i.ibb.co/ejemplo/blog.jpg", resultado.get(0).getUrl());
    }

    @Test
    public void testObtenerImagenBlogPorId_Exitoso() {
        // GIVEN
        when(imagenBlogRepository.findById(1)).thenReturn(Optional.of(createImagenBlog()));

        // WHEN
        ImagenBlogDTO resultado = imagenBlogService.obtenerImagenBlogPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("https://i.ibb.co/ejemplo/blog.jpg", resultado.getUrl());
    }

    @Test
    public void testObtenerImagenBlogPorId_NoEncontrado() {
        // GIVEN
        when(imagenBlogRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            imagenBlogService.obtenerImagenBlogPorId(99);
        });

        assertEquals("Imagen de blog no encontrada con ID: 99", exception.getMessage());
    }

    @Test
    public void testListarPorBlog() {
        // GIVEN
        when(imagenBlogRepository.findByIdBlog(1)).thenReturn(List.of(createImagenBlog()));

        // WHEN
        List<ImagenBlogDTO> resultado = imagenBlogService.listarPorBlog(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    public void testGuardarImagenBlog() {
        // GIVEN
        ImagenBlog imagenInput = createImagenBlog();
        when(imagenBlogRepository.save(any(ImagenBlog.class))).thenReturn(imagenInput);

        // WHEN
        ImagenBlogDTO resultado = imagenBlogService.guardarImagenBlog(imagenInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("https://i.ibb.co/ejemplo/blog.jpg", resultado.getUrl());
    }

    @Test
    public void testActualizarImagenBlog() {
        // GIVEN
        ImagenBlog imagenOriginal = createImagenBlog();
        ImagenBlog nuevosDatos = new ImagenBlog();
        nuevosDatos.setUrl("https://i.ibb.co/ejemplo/blog-nueva.jpg");

        when(imagenBlogRepository.findById(1)).thenReturn(Optional.of(imagenOriginal));
        when(imagenBlogRepository.save(any(ImagenBlog.class))).thenReturn(imagenOriginal);

        // WHEN
        ImagenBlogDTO resultado = imagenBlogService.actualizarImagenBlog(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("https://i.ibb.co/ejemplo/blog-nueva.jpg", resultado.getUrl());
    }

    @Test
    public void testEliminarImagenBlog_Exitoso() {
        // GIVEN
        when(imagenBlogRepository.existsById(1)).thenReturn(true);

        // WHEN
        imagenBlogService.eliminarImagenBlog(1);

        // THEN
        verify(imagenBlogRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarImagenBlog_NoEncontrado() {
        // GIVEN
        when(imagenBlogRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            imagenBlogService.eliminarImagenBlog(99);
        });

        assertEquals("Imagen de blog no encontrada con ID: 99", exception.getMessage());
        verify(imagenBlogRepository, never()).deleteById(any());
    }
}