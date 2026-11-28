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

import vet_pokemon.vet_backend.dto.BlogDTO;
import vet_pokemon.vet_backend.model.Blog;
import vet_pokemon.vet_backend.model.ImagenBlog;
import vet_pokemon.vet_backend.repository.BlogRepository;

@SpringBootTest
public class BlogServiceTest {

    @Autowired
    private BlogService blogService;

    @MockitoBean
    private BlogRepository blogRepository;

    private Blog createBlog() {
        ImagenBlog img = new ImagenBlog();
        img.setId(1);
        img.setUrl("https://i.ibb.co/ejemplo/pikachu-cuidados.jpg");

        Blog blog = new Blog();
        blog.setId(1);
        blog.setTitulo("Cuidados básicos de Pikachu");
        blog.setContenido("Guía completa sobre alimentación y descanso eléctrico.");
        blog.setFechaPublicacion(LocalDateTime.of(2026, 11, 28, 18, 0));
        blog.setImagenes(List.of(img));
        return blog;
    }

    @Test
    public void testListarBlogs() {
        // GIVEN
        when(blogRepository.findAll()).thenReturn(List.of(createBlog()));

        // WHEN
        List<BlogDTO> resultado = blogService.listarBlogs();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Cuidados básicos de Pikachu", resultado.get(0).getTitulo());
        assertEquals(1, resultado.get(0).getImagenes().size());
        assertEquals("https://i.ibb.co/ejemplo/pikachu-cuidados.jpg", resultado.get(0).getImagenes().get(0));
    }

    @Test
    public void testObtenerBlogPorId_Exitoso() {
        // GIVEN
        when(blogRepository.findById(1)).thenReturn(Optional.of(createBlog()));

        // WHEN
        BlogDTO resultado = blogService.obtenerBlogPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Cuidados básicos de Pikachu", resultado.getTitulo());
    }

    @Test
    public void testObtenerBlogPorId_NoEncontrado() {
        // GIVEN
        when(blogRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            blogService.obtenerBlogPorId(99);
        });

        // THEN
        assertEquals("Blog no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testBuscarPorTitulo() {
        // GIVEN
        when(blogRepository.findByTituloContainingIgnoreCase("Pikachu")).thenReturn(List.of(createBlog()));

        // WHEN
        List<BlogDTO> resultado = blogService.buscarPorTitulo("Pikachu");

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Cuidados básicos de Pikachu", resultado.get(0).getTitulo());
    }

    @Test
    public void testGuardarBlog_Exitoso() {
        // GIVEN
        Blog blogInput = createBlog();
        blogInput.setFechaPublicacion(null); // Verifica que asigne LocalDateTime.now()
        when(blogRepository.existsByTituloIgnoreCase("Cuidados básicos de Pikachu")).thenReturn(false);
        when(blogRepository.save(any(Blog.class))).thenAnswer(inv -> inv.getArgument(0));

        // WHEN
        BlogDTO resultado = blogService.guardarBlog(blogInput);

        // THEN
        assertNotNull(resultado);
        assertNotNull(resultado.getFechaPublicacion());
        assertEquals("Cuidados básicos de Pikachu", resultado.getTitulo());
    }

    @Test
    public void testGuardarBlog_Duplicado_LanzaExcepcion() {
        // GIVEN
        Blog blogInput = createBlog();
        when(blogRepository.existsByTituloIgnoreCase("Cuidados básicos de Pikachu")).thenReturn(true);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            blogService.guardarBlog(blogInput);
        });

        // THEN
        assertEquals("Ya existe un blog con ese titulo", exception.getMessage());
        verify(blogRepository, never()).save(any());
    }

    @Test
    public void testActualizarBlog() {
        // GIVEN
        Blog blogOriginal = createBlog();
        Blog nuevosDatos = new Blog();
        nuevosDatos.setTitulo("Cuidados avanzados de Raichu");
        nuevosDatos.setContenido("Contenido actualizado tras evolución.");

        when(blogRepository.findById(1)).thenReturn(Optional.of(blogOriginal));
        when(blogRepository.save(any(Blog.class))).thenReturn(blogOriginal);

        // WHEN
        BlogDTO resultado = blogService.actualizarBlog(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Cuidados avanzados de Raichu", resultado.getTitulo());
        assertEquals("Contenido actualizado tras evolución.", resultado.getContenido());
    }

    @Test
    public void testEliminarBlog_Exitoso() {
        // GIVEN
        when(blogRepository.existsById(1)).thenReturn(true);

        // WHEN
        blogService.eliminarBlog(1);

        // THEN
        verify(blogRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarBlog_NoEncontrado() {
        // GIVEN
        when(blogRepository.existsById(99)).thenReturn(false);

        // WHEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            blogService.eliminarBlog(99);
        });

        // THEN
        assertEquals("Blog no encontrado con ID: 99", exception.getMessage());
        verify(blogRepository, never()).deleteById(any());
    }
}
