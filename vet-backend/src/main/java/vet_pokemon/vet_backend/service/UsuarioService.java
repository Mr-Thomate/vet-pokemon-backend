package vet_pokemon.vet_backend.service;

import vet_pokemon.vet_backend.exception.ConflictoException;
import vet_pokemon.vet_backend.exception.RecursoNoEncontradoException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import vet_pokemon.vet_backend.repository.UsuarioRepository;
import vet_pokemon.vet_backend.model.Usuario;
import vet_pokemon.vet_backend.dto.UsuarioDTO;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import vet_pokemon.vet_backend.dto.LoginDTO;
import vet_pokemon.vet_backend.dto.SessionDTO;
import vet_pokemon.vet_backend.model.Rol;
import vet_pokemon.vet_backend.repository.RolRepository;

@Service
@Transactional
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private JwtService jwtService;

    // Convierte la contraseña en un código ilegible (hash) antes de guardarla (encripta la contraseña)
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Get all
    public List<UsuarioDTO> obtenerTodos(){
        return usuarioRepository.findAll().stream()
                    .map(this::convertirADTO)
                    .collect(Collectors.toList());
    }

    // Buscar por ID
    public UsuarioDTO buscarPorId(Integer id){
        return usuarioRepository.findById(id)
                .map(this::convertirADTO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Error: No se encontro el usuario con ID: " + id));
    }

    // Guardar
    public Usuario guardar(Usuario user){
        if (usuarioRepository.existsByCorreoIgnoreCase(user.getCorreo())){
            throw new ConflictoException("El correo ya se encuentra registrado");
        }
        if (user.getContrasena() == null || user.getContrasena().isBlank()){
            throw new ConflictoException("La contraseña es obligatoria");
        }
        // Si no se indica rol, el usuario queda como CLIENTE
        List<Rol> clientes = rolRepository.findByNombre("CLIENTE");
        if (user.getRol() == null && !clientes.isEmpty()){
            user.setRol(clientes.get(0));
        }
        user.setContrasena(encoder.encode(user.getContrasena()));
        return usuarioRepository.save(user);
    }

    // Login: revisa correo y contraseña. Si fallan, responde 401.(no autorizado)
    public SessionDTO login(LoginDTO datos){
        Usuario user = usuarioRepository.findByCorreoIgnoreCase(datos.getCorreo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        if (user.getContrasena() == null || datos.getContrasena() == null
                || !encoder.matches(datos.getContrasena(), user.getContrasena())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }

        SessionDTO sesion = new SessionDTO();
        sesion.setIdUsuario(user.getId());
        sesion.setNombre(user.getPnombre());
        if (user.getRol() != null){
            sesion.setRol(user.getRol().getNombreRol());
        }
        sesion.setToken(jwtService.generar(user));
        return sesion;
    }

    // Eliminar no se usará.

    // Actualizar
    public Usuario actualizar(Integer id, Usuario usuario){
        Usuario user = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Error: El usuario con ID: " + id + " no existe!"));
        if(usuario.getPnombre() != null){
            user.setPnombre(usuario.getPnombre());
        }
        if(usuario.getSnombre() != null){
            user.setSnombre(usuario.getSnombre());
        }
        if(usuario.getPapellido() != null){
            user.setPapellido(usuario.getPapellido());
        }
        if(usuario.getSapellido() != null){
            user.setSapellido(usuario.getSapellido());
        }
        if(usuario.getFechaNacimiento() != null){
            user.setFechaNacimiento(usuario.getFechaNacimiento());
        }
        if(usuario.getCorreo() != null){
            // Solo se revisa si el correo realmente cambia
            if (!usuario.getCorreo().equalsIgnoreCase(user.getCorreo())
                    && usuarioRepository.existsByCorreoIgnoreCase(usuario.getCorreo())){
                throw new ConflictoException("El correo ya se encuentra registrado");
            }
            user.setCorreo(usuario.getCorreo());
        }
        if(usuario.getRol() != null){
            user.setRol(usuario.getRol());
        }
        if(usuario.getComuna() != null){
            user.setComuna(usuario.getComuna());
        }

        return usuarioRepository.save(user);
    }

    // Conversor de DTO
    private UsuarioDTO convertirADTO(Usuario user){
        UsuarioDTO dto = new UsuarioDTO();

        dto.setId(user.getId());

        // Manejo de nombre: primer nombre + (segundo nombre) + primer apellido + (segundo apellido)
        // Los campos opcionales (snombre y sapellido) pueden venir null, por eso se revisan antes de usarlos.
        String nombreCompleto = user.getPnombre();
        if (user.getSnombre() != null && !user.getSnombre().isBlank()){
            nombreCompleto += " " + user.getSnombre();
        }
        nombreCompleto += " " + user.getPapellido();
        if (user.getSapellido() != null && !user.getSapellido().isBlank()){
            nombreCompleto += " " + user.getSapellido();
        }
        dto.setNombre(nombreCompleto);

        // Manejo de fecha nacimiento
        dto.setFechaNacimiento(user.getFechaNacimiento().toString());

        // Manejo del nombre del rol (el rol puede ser null)
        if (user.getRol() != null){
            dto.setNombreRol(user.getRol().getNombreRol());
        }

        dto.setCorreo(user.getCorreo());

        // Manejo del nombre de la comuna (la comuna puede ser null)
        if (user.getComuna() != null){
            dto.setNombrecomuna(user.getComuna().getNombreComuna());
        }

        return dto;
    }

}
