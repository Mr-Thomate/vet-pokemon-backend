package vet_pokemon.vet_backend.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import vet_pokemon.vet_backend.model.Usuario;

/** Crea el token que recibe el usuario al iniciar sesión. */
@Service
public class JwtService {

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generar(Usuario user) {
        Instant ahora = Instant.now();
        JwtClaimsSet.Builder datos = JwtClaimsSet.builder()
                .subject(String.valueOf(user.getId()))        // quién es
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofHours(2)));  // cuándo deja de servir
        if (user.getRol() != null) {
            datos.claim("rol", user.getRol().getNombreRol().toUpperCase()); // qué puede hacer
        }
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, datos.build())).getTokenValue();
    }
}
