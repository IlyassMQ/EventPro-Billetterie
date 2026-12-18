package org.example.eventpro_billetterie.DTO.Request;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Builder
@Jacksonized

public class RegisterRequest {
    private String userName;
    private String email;
    private String password;

}
