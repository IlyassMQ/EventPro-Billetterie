package org.example.eventpro_billetterie.Service;

import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.parser.Authorization;
import org.example.eventpro_billetterie.DTO.Request.ClientRegistrationRequest;
import org.example.eventpro_billetterie.DTO.Response.UserResponse;
import org.example.eventpro_billetterie.Entity.Client;
import org.example.eventpro_billetterie.Entity.User;
import org.example.eventpro_billetterie.Exception.EmailAlreadyExistsException;
import org.example.eventpro_billetterie.Exception.UserAlreadyRegistered;
import org.example.eventpro_billetterie.Exception.UserNotFound;
import org.example.eventpro_billetterie.Mapper.UserMapper;
import org.example.eventpro_billetterie.Repository.ClientRepository;
import org.example.eventpro_billetterie.Repository.UserRepository;
import org.example.eventpro_billetterie.Security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class ClientRegistrationService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponse registerClient(JwtAuthenticationToken authentication, ClientRegistrationRequest request) {


        if (!authentication.getAuthorities().stream().anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CLIENT"))) {
            throw new AccessDeniedException("Only clients can register");
        }

        Jwt jwt = authentication.getToken();

        String keycloakId = jwt.getSubject();
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");

        if (userRepository.findByKeycloakId(keycloakId).isPresent()) {
            throw new UserAlreadyRegistered("User is already registered");
        }

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        Client client = new Client(username, email, request.getPhone(), keycloakId);
        clientRepository.save(client);

        return userMapper.toResponse(client);
    }


    public UserResponse getCurrentUser() {

        String keycloakId = SecurityUtils.getCurrentKeycloakId();

        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFound("Profile Not Found"));


        return userMapper.toResponse(user);
    }
}