package cl.digitalfix.bff.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.authorization.AuthorityAuthorizationManager.hasAnyRole;
import static org.springframework.security.authorization.AuthorityAuthorizationManager.hasAuthority;
import static org.springframework.security.authorization.AuthorizationManagers.allOf;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain configurarSeguridad(HttpSecurity http, JwtAuthenticationConverter conversorJwt) throws Exception {
        http
            // La API recibe tokens Bearer y no utiliza sesiones ni cookies de autenticación.
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sesion ->
                sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(solicitudes -> solicitudes
                .requestMatchers(HttpMethod.GET, "/healthz").permitAll()
                .requestMatchers("/api/catalog/spare-parts/discount-stock", "/api/catalog/spare-parts/discount-stock/**").denyAll()
                .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                // Audit conserva el historial aunque la orden haya sido eliminada.
                .requestMatchers(HttpMethod.GET, "/api/workorders/*/history")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Auditor")))
                .requestMatchers(HttpMethod.GET, "/api/catalog/services")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers(HttpMethod.GET, "/api/catalog/spare-parts", "/api/catalog/technicians")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador")))
                .requestMatchers(HttpMethod.POST, "/api/catalog/services", "/api/catalog/spare-parts")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin")))
                .requestMatchers(HttpMethod.PUT, "/api/catalog/services/*", "/api/catalog/spare-parts/*")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin")))
                .requestMatchers(HttpMethod.DELETE, "/api/catalog/services/*", "/api/catalog/spare-parts/*")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin")))
                .requestMatchers(HttpMethod.GET, "/api/perfil", "/api/workorders", "/api/workorders/*")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers(HttpMethod.POST, "/api/workorders")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers(HttpMethod.PUT, "/api/workorders/*/status")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador")))
                .requestMatchers(HttpMethod.PUT, "/api/workorders/*/repuestos")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador")))
                .requestMatchers(HttpMethod.PATCH, "/api/workorders/*/contactos")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers(HttpMethod.PUT, "/api/workorders/*")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers(HttpMethod.DELETE, "/api/workorders/*")
                    .access(allOf(hasAuthority("SCOPE_access_as_user"), hasAnyRole("Admin", "Operador", "Cliente")))
                .requestMatchers("/api/catalog/**", "/api/workorders", "/api/workorders/**").denyAll()
                // Las demás rutas requieren el permiso delegado de nuestra API.
                .anyRequest().hasAuthority("SCOPE_access_as_user")
            )
            .oauth2ResourceServer(recurso -> recurso
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(conversorJwt)
                )
            );

        return http.build();
    }

}
