package org.example.eventpro_billetterie.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.ClientRegistrationRequest;
import org.example.eventpro_billetterie.DTO.Response.UserResponse;
import org.example.eventpro_billetterie.Entity.Client;
import org.example.eventpro_billetterie.Service.ClientRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientRegistrationController {

    private final ClientRegistrationService clientRegistrationService;

//    @PostMapping("/register")
//    @ResponseStatus(HttpStatus.CREATED)
//    public UserResponse registerClient(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ClientRegistrationRequest request) {
//
//        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);
//
//       return clientRegistrationService.registerClient(authentication, request);
//
//    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerClient(@CurrentSecurityContext(expression = "authentication") JwtAuthenticationToken authentication,
            @Valid @RequestBody ClientRegistrationRequest request) {

        return clientRegistrationService.registerClient(authentication, request);


    }
}