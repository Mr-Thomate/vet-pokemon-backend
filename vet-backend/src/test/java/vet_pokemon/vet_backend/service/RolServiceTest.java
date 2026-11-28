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

import vet_pokemon.vet_backend.dto.RolDTO;
import vet_pokemon.vet_backend.model.Rol;
import vet_pokemon.vet_backend.repository.RolRepository;

@SpringBootTest
public class RolServiceTest {

    @Autowired
    private RolService rolService;

    @MockitoBean
    private RolRepository rolRepository;

    private Rol createRol() {
        Rol rol = new Rol();
        rol.setId(1);
        rol.setNombreRol("ADMIN");
        return rol;
    }

    @Test
    public void testListarRoles() {
        // GIVEN
        when(rolRepository.findAll()).thenReturn(List.of(createRol()));

        // WHEN
        List<RolDTO> resultado = rolService.listarRoles();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("ADMIN", resultado.get(0).getNombrerol());
    }

    @Test
    public void testObtenerRolPorId_Exitoso() {
        // GIVEN
        when(rolRepository.findById(1)).thenReturn(Optional.of(createRol()));

        // WHEN
        RolDTO resultado = rolService.obtenerRolPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("ADMIN", resultado.getNombrerol());
    }

    @Test
    public void testObtenerRolPorId_NoEncontrado() {
        // GIVEN
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN & THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rolService.obtenerRolPorId(99);
        });

        assertEquals("Rol no encontrado con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardarRol_Exitoso() {
        // GIVEN
        Rol rolInput = createRol();
        when(rolRepository.existsByNombreRolIgnoreCase("ADMIN")).thenReturn(false);
        when(rolRepository.save(any(Rol.class))).thenReturn(rolInput);

        // WHEN
        RolDTO resultado = rolService.guardarRol(rolInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("ADMIN", resultado.getNombrerol());
    }

    @Test
    public void testGuardarRol_Duplicado_LanzaExcepcion() {
        // GIVEN
        Rol rolInput = createRol();
        when(rolRepository.existsByNombreRolIgnoreCase("ADMIN")).thenReturn(true);

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rolService.guardarRol(rolInput);
        });

        assertEquals("El rol ya se encuentra registrado", exception.getMessage());
        verify(rolRepository, never()).save(any());
    }

    @Test
    public void testActualizarRol() {
        // GIVEN
        Rol rolOriginal = createRol();
        Rol nuevosDatos = new Rol();
        nuevosDatos.setNombreRol("CLIENTE");

        when(rolRepository.findById(1)).thenReturn(Optional.of(rolOriginal));
        when(rolRepository.save(any(Rol.class))).thenReturn(rolOriginal);

        // WHEN
        RolDTO resultado = rolService.actualizarRol(1, nuevosDatos);

        // THEN
        assertNotNull(resultado);
        assertEquals("CLIENTE", resultado.getNombrerol());
    }

    @Test
    public void testEliminarRol_Exitoso() {
        // GIVEN
        when(rolRepository.existsById(1)).thenReturn(true);

        // WHEN
        rolService.eliminarRol(1);

        // THEN
        verify(rolRepository, times(1)).deleteById(1);
    }

    @Test
    public void testEliminarRol_NoEncontrado() {
        // GIVEN
        when(rolRepository.existsById(99)).thenReturn(false);

        // WHEN   THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rolService.eliminarRol(99);
        });

        assertEquals("Rol no encontrado con ID: 99", exception.getMessage());
        verify(rolRepository, never()).deleteById(any());
    }
}