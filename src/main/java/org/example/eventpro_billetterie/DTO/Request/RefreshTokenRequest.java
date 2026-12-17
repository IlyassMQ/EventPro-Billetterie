package org.example.eventpro_billetterie.DTO.Request;


import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Builder
@Jacksonized
public class RefreshTokenRequest {

    private String refreshToken;
}
