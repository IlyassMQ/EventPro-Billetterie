
package org.example.eventpro_billetterie.config;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.Security.JwtAuthenticationFilter;
import org.example.eventpro_billetterie.Security.RestAccessDeniedHandler;
import org.example.eventpro_billetterie.Security.RestAuthenticationEntryPoint;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/logout"
                        ).permitAll()

                        // Authenticated user profile
                        .requestMatchers(HttpMethod.GET, "/api/auth/me")
                        .authenticated()

                        // Promotion consultation - must be before public event rule
                        .requestMatchers(HttpMethod.GET, "/api/events/*/promotions")
                        .authenticated()

                        // Public event consultation
                        .requestMatchers(HttpMethod.GET, "/api/events", "/api/events/**")
                        .permitAll()

                        // Event management
                        .requestMatchers(HttpMethod.POST, "/api/events/**")
                        .hasAnyRole("ORGANISATEUR", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/events/**")
                        .hasAnyRole("ORGANISATEUR", "ADMIN")

                        // Promotion creation
                        .requestMatchers(HttpMethod.POST, "/api/events/promotions")
                        .hasAnyRole("ORGANISATEUR", "ADMIN")

                        // Reservations
                        .requestMatchers(HttpMethod.POST, "/api/reservations/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/reservations/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/reservations/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Payments
                        .requestMatchers(HttpMethod.POST, "/api/payments/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Refund requests
                        .requestMatchers(HttpMethod.POST, "/api/payment/refunds/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Refund approval and rejection
                        .requestMatchers(HttpMethod.PATCH, "/api/payment/refunds/**")
                        .hasRole("ADMIN")

                        // Client ticket consultation
                        .requestMatchers(HttpMethod.GET, "/api/tickets/client/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Organizer ticket consultation
                        .requestMatchers(HttpMethod.GET, "/api/tickets/organizer")
                        .hasAnyRole("ORGANISATEUR", "ADMIN")

                        // Ticket validation
                        .requestMatchers(HttpMethod.PATCH, "/api/tickets/**")
                        .hasAnyRole("AGENT", "ADMIN")

                        // User management: ADMIN only
                        .requestMatchers("/api/users/**")
                        .hasRole("ADMIN")

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )

                // JWT authentication filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }


    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {

        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(jwtAuthenticationFilter);

        registration.setEnabled(false);

        return registration;
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
