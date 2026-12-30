package org.example.eventpro_billetterie.DTO.Request;


import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Builder
@Jacksonized
public class ClientRegistrationRequest {

    @NotBlank(message = "Phone number is required")
    private String phone;

}
