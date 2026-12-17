package org.example.eventpro_billetterie.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.eventpro_billetterie.Entity.Enums.Role;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class CurrentUserResponse {

    private UUID id;
    private String userName;
    private String email;
    private Role role;
}