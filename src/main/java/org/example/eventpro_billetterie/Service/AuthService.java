
package org.example.eventpro_billetterie.Service;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Response.CurrentUserResponse;
import org.example.eventpro_billetterie.DTO.Response.RefreshTokenResult;
import org.example.eventpro_billetterie.DTO.Response.TokenResponse;
import org.example.eventpro_billetterie.Entity.User;
import org.example.eventpro_billetterie.Repository.UserRepository;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public TokenResponse login(String userName, String password) {

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        String accessToken = jwtService.generateAccessToken(
                user.getUserName(),
                List.of(user.getRole().name())
        );

        String refreshToken = refreshTokenService.generateRefreshToken(user);


        TokenResponse tokenResponse = TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken).build();
        return tokenResponse;
    }

    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {

        RefreshTokenResult result = refreshTokenService.rotateRefreshToken(rawRefreshToken);

        User user = result.getUser();

        String accessToken = jwtService.generateAccessToken(
                user.getUserName(),
                List.of(user.getRole().name())
        );


        TokenResponse tokenResponse = TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(result.getRefreshToken()).build();

        return tokenResponse;

        
        
    }


    public CurrentUserResponse getCurrentUser(CustomUserDetails userDetails) {

        User user = userDetails.getUser();

        return new CurrentUserResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getRole()
        );
    }


    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
    }


}
