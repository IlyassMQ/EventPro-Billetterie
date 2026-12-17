
package org.example.eventpro_billetterie.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@Jacksonized
public class LoginRequest {

    @NotBlank
    private String userName;

    @NotBlank
    private String password;
}
