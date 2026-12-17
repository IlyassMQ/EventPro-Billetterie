package org.example.eventpro_billetterie.DTO.Response;

import lombok.*;

@Getter
@Builder
public class TokenResponse {

    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";

}
