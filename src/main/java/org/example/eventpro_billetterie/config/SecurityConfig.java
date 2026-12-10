package org.example.eventpro_billetterie.config;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.Security.RestAccessDeniedHandler;
import org.example.eventpro_billetterie.Security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


                //Enable cors configuration
        http.cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                //Enable HTTP Basic Auth
                .httpBasic(basic ->
                        basic.realmName("EventPro")
                )

                //JSON response for 401 and 403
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

                        //Create and publish events
                        .requestMatchers(HttpMethod.POST,
                                "/api/events/**").hasAnyRole("ORGANISATEUR", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/events/**").hasAnyRole("ORGANISATEUR", "ADMIN")

                        //Create and cancel reservation
                        .requestMatchers(HttpMethod.POST,
                                "/api/reservations/**").hasRole("CLIENT")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/reservations/**").hasRole("CLIENT")

                        //Create payment
                        .requestMatchers(HttpMethod.POST,
                                "/api/payments/**").hasRole("CLIENT")

                        //Create refund
                        .requestMatchers(HttpMethod.POST,
                                "/api/payment/refunds/**").hasAnyRole("CLIENT", "ADMIN")

                        //Approve or reject refund
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/payment/refunds/**").hasRole("ADMIN")

                        //Consult client tickets
                        .requestMatchers(HttpMethod.GET,
                                "/api/tickets/client/**").hasAnyRole("CLIENT", "ADMIN")

                        //Validate ticket
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/tickets/**").hasAnyRole("AGENT_CONTROLE", "ADMIN")

                        //Profile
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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles("ADMIN")
                .build();

        UserDetails organisateur = User.builder()
                .username("organisateur")
                .password(passwordEncoder.encode("Orga@123"))
                .roles("ORGANISATEUR")
                .build();

        UserDetails agent = User.builder()
                .username("agent")
                .password(passwordEncoder.encode("Agent@123"))
                .roles("AGENT_CONTROLE")
                .build();

        UserDetails client = User.builder()
                .username("client")
                .password(passwordEncoder.encode("Client@123"))
                .roles("CLIENT")
                .build();

        return new InMemoryUserDetailsManager(
                admin,
                organisateur,
                agent,
                client
        );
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
