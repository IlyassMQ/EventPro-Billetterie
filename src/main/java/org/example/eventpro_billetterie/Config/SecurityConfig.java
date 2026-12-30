package org.example.eventpro_billetterie.Config;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.Security.KeycloakJwtAuthenticationConverter;
import org.example.eventpro_billetterie.Security.RestAccessDeniedHandler;
import org.example.eventpro_billetterie.Security.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;


@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter) throws Exception {

        // Enable CORS configuration
        http.cors(Customizer.withDefaults())

                // Disable CSRF for stateless Bearer JWT API
                .csrf(csrf -> csrf.disable())

                // Stateless session management
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // OAuth2 Resource Server (Keycloak JWT)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtAuthenticationConverter))
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // JSON response for 401 and 403
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // Authorization rules
                .authorizeHttpRequests(auth -> auth

                        // Public event list
                        .requestMatchers(HttpMethod.GET,
                                "/api/events",
                                "/api/events/**").permitAll()

                        // Create and publish events
                        .requestMatchers(HttpMethod.POST,
                                "/api/events/**").hasAnyRole("ORGANISATEUR", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/events/**").hasAnyRole("ORGANISATEUR", "ADMIN")

                        // Create and cancel reservation
                        .requestMatchers(HttpMethod.POST,
                                "/api/reservations/**").hasRole("CLIENT")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/reservations/**").hasRole("CLIENT")

                        // Create payment
                        .requestMatchers(HttpMethod.POST,
                                "/api/payments/**").hasRole("CLIENT")

                        // Create refund
                        .requestMatchers(HttpMethod.POST,
                                "/api/payment/refunds/**").hasAnyRole("CLIENT", "ADMIN")

                        // Approve or reject refund
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/payment/refunds/**").hasRole("ADMIN")

                        // Consult client tickets
                        .requestMatchers(HttpMethod.GET,
                                "/api/tickets/client/**").hasAnyRole("CLIENT", "ADMIN")

                        // Validate ticket
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/tickets/**").hasAnyRole("AGENT_CONTROLE", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/clients/register")
                        .hasRole("CLIENT")

                        // Profile
                        .requestMatchers(HttpMethod.GET,
                                "/api/auth/me").authenticated()

                        // Administration
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // All other endpoints require authentication
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withIssuerLocation(issuerUri).build();
            //Check that the jwt is by the exact realm that we use in the proj
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuerUri);
        //Check the audiance have to be event-pro
        OAuth2TokenValidator<Jwt> withAudience = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD,
                aud -> aud != null && aud.contains("eventpro-api")
        );

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(withIssuer, withAudience));
        return decoder;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}