package vet_pokemon.vet_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import vet_pokemon.vet_backend.assembler.UsuarioModelAssembler;
import vet_pokemon.vet_backend.dto.UsuarioDTO;
import vet_pokemon.vet_backend.exception.ErrorRespuesta;
import vet_pokemon.vet_backend.model.Usuario;
import vet_pokemon.vet_backend.service.UsuarioService;

import vet_pokemon.vet_backend.dto.LoginDTO;
import vet_pokemon.vet_backend.dto.SessionDTO;

@Tag(name = "Usuarios", description = "Operaciones CRUD para los usuarios")
@RestController 
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    @Autowired 
    private UsuarioService usuarioService;

    @Autowired 
    private UsuarioModelAssembler assembler;
    
    @Operation(summary = "Listar todos los usuarios")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Éxito", content = @Content(mediaType = "application/hal+json", schema = @Schema(implementation = UsuarioDTO.class))),
        @ApiResponse(responseCode = "204", description = "Sin contenido", content = @Content)
    })
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<CollectionModel<EntityModel<UsuarioDTO>>> obtenerTodos() {
        List<EntityModel<UsuarioDTO>> usuarios = usuarioService.obtenerTodos().stream()
                .map(assembler::toModel).collect(Collectors.toList());
        if (usuarios.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(CollectionModel.of(usuarios, linkTo(methodOn(UsuarioController.class).obtenerTodos()).withSelfRel()));
    }

    @Operation(summary = "Obtener usuario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Éxito", content = @Content(mediaType = "application/hal+json", schema = @Schema(implementation = UsuarioDTO.class))),
        @ApiResponse(responseCode = "404", description = "No encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or #p0.toString() == authentication.name")
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<UsuarioDTO>> obtenerPorId(@PathVariable Integer id) {
        UsuarioDTO dto = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(assembler.toModel(dto));
    }

    @Operation(summary = "Crear usuario", description = "Registra un nuevo usuario. El rol y la comuna se envían como objetos con su id, por ejemplo: \"rol\": { \"id\": 3 }")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado con éxito", content = @Content(mediaType = "application/hal+json", schema = @Schema(implementation = UsuarioDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en la petición", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class))),
        @ApiResponse(responseCode = "409", description = "Correo ya registrado o relación inexistente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class)))
    })
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<UsuarioDTO>> crear(@Valid @RequestBody Usuario nuevo, Authentication auth) {
        // Sin esto, enviar un id existente sobrescribiría esa cuenta
        nuevo.setId(null);
        // Solo un admin elige el rol; el resto se registra como CLIENTE
        if (!esAdmin(auth)) {
            nuevo.setRol(null);
        }
        Usuario guardado = usuarioService.guardar(nuevo);
        // Se vuelve a buscar para que el DTO traiga el nombre del rol y de la comuna ya cargados
        UsuarioDTO dto = usuarioService.buscarPorId(guardado.getId());
        return ResponseEntity
                .created(linkTo(methodOn(UsuarioController.class).obtenerPorId(dto.getId())).toUri())
                .body(assembler.toModel(dto));
    }

    @Operation(summary = "Actualizar usuario", description = "Modifica los datos del usuario indicado según su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado con éxito", content = @Content(mediaType = "application/hal+json", schema = @Schema(implementation = UsuarioDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en la petición", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class))),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado con el ID proporcionado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class))),
        @ApiResponse(responseCode = "409", description = "Correo ya registrado o relación inexistente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or #p0.toString() == authentication.name")
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<UsuarioDTO>> actualizar(@PathVariable Integer id, @Valid @RequestBody Usuario datos, Authentication auth) {
        // Un usuario puede editar su perfil, pero no cambiarse el rol
        if (!esAdmin(auth)) {
            datos.setRol(null);
        }
        usuarioService.actualizar(id, datos);
        // Se vuelve a buscar para que el DTO traiga el nombre del rol y de la comuna ya cargados
        UsuarioDTO dto = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(assembler.toModel(dto));
    }

    @Operation(summary = "Iniciar sesión", description = "Valida correo y contraseña. Responde 401 si son incorrectos")
    @PostMapping("/login")
    public ResponseEntity<SessionDTO> login(@RequestBody LoginDTO datos) {
        return ResponseEntity.ok(usuarioService.login(datos));
    }

    private boolean esAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
