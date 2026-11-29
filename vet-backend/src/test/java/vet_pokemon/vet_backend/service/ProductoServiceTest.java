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

import vet_pokemon.vet_backend.dto.ProductoDTO;
import vet_pokemon.vet_backend.model.Categoria;
import vet_pokemon.vet_backend.model.Producto;
import vet_pokemon.vet_backend.model.Tipo;
import vet_pokemon.vet_backend.repository.ProductoRepository;

@SpringBootTest
public class ProductoServiceTest {

    @Autowired
    private ProductoService productoService;

    @MockitoBean
    private ProductoRepository productoRepository;

    private Producto createProducto() {
        Categoria categoria = new Categoria();
        categoria.setId(1);
        categoria.setNombre("Perros");

        Tipo tipo = new Tipo();
        tipo.setId(1);
        tipo.setNombre("Alimento");

        Producto producto = new Producto();
        producto.setId(1);
        producto.setNombre("Poké-Croquetas");
        producto.setDescripcion("Alimento nutritivo para mascotas");
        producto.setPrecio(12990);
        producto.setStock(50);
        producto.setCategoria(categoria);
        producto.setTipo(tipo);
        return producto;
    }

    @Test
    public void testListarProductos() {
        // GIVEN
        when(productoRepository.findAll()).thenReturn(List.of(createProducto()));

        // WHEN
        List<ProductoDTO> resultado = productoService.listarProductos();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Poké-Croquetas", resultado.get(0).getNombre());
        assertEquals("Perros", resultado.get(0).getNombreCategoria());
        assertEquals("Alimento", resultado.get(0).getNombreTipo());
    }

    @Test
    public void testObtenerProductoPorId_Exitoso() {
        // GIVEN
        when(productoRepository.findById(1)).thenReturn(Optional.of(createProducto()));

        // WHEN
        ProductoDTO resultado = productoService.obtenerProductoPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals(12990, resultado.getPrecio());
    }

    @Test
    public void testObtenerProductoPorId_NoEncontrado() {
        // GIVEN
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.obtenerProductoPorId(99);
        });

        assertEquals("Producto no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardarProducto_Exitoso() {
        // GIVEN
        Producto productoInput = createProducto();
        when(productoRepository.existsByNombreIgnoreCase("Poké-Croquetas")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(productoInput);

        // WHEN
        ProductoDTO resultado = productoService.guardarProducto(productoInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Poké-Croquetas", resultado.getNombre());
    }

    @Test
    public void testGuardarProducto_Duplicado_LanzaExcepcion() {
        // GIVEN
        Producto productoInput = createProducto();
        when(productoRepository.existsByNombreIgnoreCase("Poké-Croquetas")).thenReturn(true);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.guardarProducto(productoInput);
        });

        assertEquals("El producto ya se encuentra registrado", exception.getMessage());
        verify(productoRepository, never()).save(any());
    }

    @Test
    public void testActualizarProducto() {
        // GIVEN
        Producto productoOriginal = createProducto();
        Producto nuevosDatos = new Producto();
        nuevosDatos.setNombre("Super Poké-Croquetas");
        nuevosDatos.setDescripcion("Fórmula mejorada");
        nuevosDatos.setPrecio(15990);
        nuevosDatos.setStock(30);

        when(productoRepository.findById(1)).thenReturn(Optional.of(productoOriginal));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoOriginal);

        // WHEN
        ProductoDTO resultado = productoService.actualizarProducto(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Super Poké-Croquetas", resultado.getNombre());
        assertEquals(15990, resultado.getPrecio());
        assertEquals(30, resultado.getStock());
    }

    @Test
    public void testEliminarProducto_Exitoso() {
        // GIVEN
        when(productoRepository.existsById(1)).thenReturn(true);

        // WHEN
        productoService.eliminarProducto(1);

        // THEN
        verify(productoRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarProducto_NoEncontrado() {
        // GIVEN
        when(productoRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.eliminarProducto(99);
        });

        assertEquals("Producto no encontrado con ID: 99", exception.getMessage());
        verify(productoRepository, never()).deleteById(any());
    }
}