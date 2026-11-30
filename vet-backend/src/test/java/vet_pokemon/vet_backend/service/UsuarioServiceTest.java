package vet_pokemon.vet_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vet_pokemon.vet_backend.dto.UsuarioDTO;
import vet_pokemon.vet_backend.model.Comuna;
import vet_pokemon.vet_backend.model.Rol;
import vet_pokemon.vet_backend.model.Usuario;
import vet_pokemon.vet_backend.repository.UsuarioRepository;

@SpringBootTest
public class UsuarioServiceTest {

    @Autowired
    private UsuarioService usuarioService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private Usuario createUsuario() {
        Rol rol = new Rol();
        rol.setId(1);
        rol.setNombreRol("CLIENTE");

        Comuna comuna = new Comuna();
        comuna.setId(1);
        comuna.setNombreComuna("Santiago");

        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setPnombre("Ash");
        usuario.setSnombre("Satoshi");
        usuario.setPapellido("Ketchum");
        usuario.setSapellido("Pueblo");
        usuario.setFechaNacimiento(LocalDate.of(2000, 5, 22));
        usuario.setCorreo("ash@pokemon.cl");
        usuario.setRol(rol);
        usuario.setComuna(comuna);
        usuario.setContrasena("1234");
        return usuario;
    }

    @Test
    public void testObtenerTodos() {
        // GIVEN
        when(usuarioRepository.findAll()).thenReturn(List.of(createUsuario()));

        // WHEN
        List<UsuarioDTO> resultado = usuarioService.obtenerTodos();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Ash Satoshi Ketchum Pueblo", resultado.get(0).getNombre());
        assertEquals("CLIENTE", resultado.get(0).getNombreRol());
        assertEquals("Santiago", resultado.get(0).getNombrecomuna());
    }

    @Test
    public void testBuscarPorId_Exitoso() {
        // GIVEN
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(createUsuario()));

        // WHEN
        UsuarioDTO resultado = usuarioService.buscarPorId(1);

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("ash@pokemon.cl", resultado.getCorreo());
    }

    @Test
    public void testBuscarPorId_NoEncontrado() {
        // GIVEN
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN y THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            usuarioService.buscarPorId(99);
        });

        assertEquals("Error: No se encontro el usuario con ID: 99", exception.getMessage());
    }

    @Test
    public void testGuardar() {
        // GIVEN
        Usuario usuarioInput = createUsuario();
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioInput);
 
        //  WHEN
        Usuario resultado = usuarioService.guardar(usuarioInput);

        // THEN
        assertNotNull(resultado);
        assertEquals("Ash", resultado.getPnombre());
    }

    @Test
    public void testActualizar_Exitoso() {
        // GIVEN
        Usuario usuarioOriginal = createUsuario();
        Usuario nuevosDatos = new Usuario();
        nuevosDatos.setPnombre("Red");
        nuevosDatos.setCorreo("red@pokemon.cl");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuarioOriginal));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioOriginal);

        // WHEN
        Usuario resultado = usuarioService.actualizar(1, nuevosDatos);

        //THEN
        assertNotNull(resultado);
        assertEquals("Red", resultado.getPnombre());
        assertEquals("red@pokemon.cl", resultado.getCorreo());
    }

    @Test
    public void testActualizar_NoEncontrado() {
        // GIVEN
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        // WHEN THEN
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            usuarioService.actualizar(99, new Usuario());
        });

        assertEquals("Error: El usuario con ID: 99 no existe!", exception.getMessage());
    }
}