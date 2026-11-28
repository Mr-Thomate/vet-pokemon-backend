package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.MetodoEnvioDTO;
import vet_pokemon.vet_backend.model.MetodoEnvio;
import vet_pokemon.vet_backend.repository.MetodoEnvioRepository;

@SpringBootTest
public class MetodoEnvioServiceTest {

    @Autowired
    private MetodoEnvioService metodoEnvioService;

    @MockitoBean
    private MetodoEnvioRepository metodoEnvioRepository;

    private MetodoEnvio createMetodoEnvio() {
        MetodoEnvio metodo = new MetodoEnvio();
        metodo.setId_Envio(1);
        metodo.setTipoEnvio("Despacho a domicilio");
        metodo.setSucursal("Casa Matriz");
        metodo.setFechaSalida(LocalDate.of(2026, 11, 28));
        metodo.setFechaEntrega(LocalDate.of(2026, 11, 30));
        return metodo;
    }

    @Test
    public void testListarMetodosEnvio() {
        // GIVEN
        when(metodoEnvioRepository.findAll()).thenReturn(List.of(createMetodoEnvio()));

        // WHEN
        List<MetodoEnvioDTO> resultado = metodoEnvioService.listarMetodosEnvio();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Despacho a domicilio", resultado.get(0).getTipoEnvio());
    }

    @Test
    public void testObtenerMetodoEnvioPorId_Exitoso() {
        // GIVEN
        when(metodoEnvioRepository.findById(1)).thenReturn(Optional.of(createMetodoEnvio()));

        // WHEN
        MetodoEnvioDTO resultado = metodoEnvioService.obtenerMetodoEnvioPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId_Envio());
        assertEquals("Casa Matriz", resultado.getSucursal());
    }

    @Test
    public void testObtenerMetodoEnvioPorId_NoEncontrado() {
        // GIVEN
        when(metodoEnvioRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoEnvioService.obtenerMetodoEnvioPorId(99);
        });

        assertEquals("Metodo de envio no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testBuscarPorTipoEnvio() {
        // GIVEN
        when(metodoEnvioRepository.findByTipoEnvio("Despacho a domicilio")).thenReturn(List.of(createMetodoEnvio()));

        // WHEN
        List<MetodoEnvioDTO> resultado = metodoEnvioService.buscarPorTipoEnvio("Despacho a domicilio");

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Despacho a domicilio", resultado.get(0).getTipoEnvio());
    }

    @Test
    public void testGuardarMetodoEnvio_Exitoso() {
        // GIVEN
        MetodoEnvio metodoInput = createMetodoEnvio();
        when(metodoEnvioRepository.findByTipoEnvio("Despacho a domicilio")).thenReturn(Collections.emptyList());
        when(metodoEnvioRepository.save(any(MetodoEnvio.class))).thenReturn(metodoInput);

        // WHEN
        MetodoEnvioDTO resultado = metodoEnvioService.guardarMetodoEnvio(metodoInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Despacho a domicilio", resultado.getTipoEnvio());
    }

    @Test
    public void testGuardarMetodoEnvio_Duplicado_LanzaExcepcion() {
        // GIVEN
        MetodoEnvio metodoInput = createMetodoEnvio();
        when(metodoEnvioRepository.findByTipoEnvio("Despacho a domicilio")).thenReturn(List.of(metodoInput));

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoEnvioService.guardarMetodoEnvio(metodoInput);
        });

        assertEquals("El metodo de envio ya se encuentra registrado", exception.getMessage());
        verify(metodoEnvioRepository, never()).save(any());
    }

    @Test
    public void testActualizarMetodoEnvio() {
        // GIVEN
        MetodoEnvio metodoOriginal = createMetodoEnvio();
        MetodoEnvio nuevosDatos = new MetodoEnvio();
        nuevosDatos.setTipoEnvio("Retiro en tienda");
        nuevosDatos.setSucursal("Providencia");

        when(metodoEnvioRepository.findById(1)).thenReturn(Optional.of(metodoOriginal));
        when(metodoEnvioRepository.save(any(MetodoEnvio.class))).thenReturn(metodoOriginal);

        // WHEN
        MetodoEnvioDTO resultado = metodoEnvioService.actualizarMetodoEnvio(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("Retiro en tienda", resultado.getTipoEnvio());
        assertEquals("Providencia", resultado.getSucursal());
    }

    @Test
    public void testEliminarMetodoEnvio_Exitoso() {
        // GIVEN
        when(metodoEnvioRepository.existsById(1)).thenReturn(true);

        // WHEN
        metodoEnvioService.eliminarMetodoEnvio(1);

        // THEN
        verify(metodoEnvioRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarMetodoEnvio_NoEncontrado() {
        // GIVEN
        when(metodoEnvioRepository.existsById(99)).thenReturn(false);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            metodoEnvioService.eliminarMetodoEnvio(99);
        });

        assertEquals("Metodo de envio no encontrado con ID: 99", exception.getMessage());
        verify(metodoEnvioRepository, never()).deleteById(any());
    }
}