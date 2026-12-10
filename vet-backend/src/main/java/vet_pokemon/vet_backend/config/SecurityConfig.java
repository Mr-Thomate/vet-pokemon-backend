package vet_pokemon.vet_backend.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.servlet.DispatcherType;

// Define quién puede entrar a cada ruta y cómo se firman y validan los JWT. 
@Configuration
@EnableMethodSecurity // activa @PreAuthorize en los controllers
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            // CSRF protege sesiones con cookies; aquí el token viaja en un header
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            // El servidor no guarda sesiones: cada petición trae su token
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Las reglas se leen de arriba hacia abajo: gana la primera que coincide
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/error", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Login y registro
                .requestMatchers(HttpMethod.POST, "/api/v1/usuarios/login", "/api/v1/usuarios").permitAll()
                // Catálogo público (solo lectura)
                .requestMatchers(HttpMethod.GET,
                        "/api/v1/productos/**", "/api/v1/categorias/**", "/api/v1/tipos/**",
                        "/api/v1/blogs/**", "/api/v1/imagenes-producto/**", "/api/v1/imagenes-blog/**",
                        "/api/v1/regiones/**", "/api/v1/comunas/**").permitAll()
                // Requieren sesión; el dueño se revisa en el controller
                .requestMatchers(HttpMethod.GET, "/api/v1/usuarios/{id}", "/api/v1/ventas/usuario/{idUsuario}").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/usuarios/{id}").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/v1/ventas/checkout").authenticated()
                // Todo lo demás es solo para administradores
                .anyRequest().hasRole("ADMIN"))
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDeRoles())));
        return http.build();
    }

    // Traduce el dato "rol": "ADMIN" del token al permiso ROLE_ADMIN de Spring
    private JwtAuthenticationConverter conversorDeRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    @Bean
    public SecretKey claveJwt(@Value("${app.jwt.secret}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveJwt) {
        return NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
