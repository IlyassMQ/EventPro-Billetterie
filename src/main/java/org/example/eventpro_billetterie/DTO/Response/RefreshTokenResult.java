package org.example.eventpro_billetterie.DTO.Response;

import lombok.Builder;
import lombok.Getter;
import org.example.eventpro_billetterie.Entity.User;


@Getter
@Builder
public class RefreshTokenResult {

   private User user;
    private String refreshToken;
}
