
package org.example.eventpro_billetterie.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.ReservationCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.ReservationResponse;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/{clientId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@PathVariable UUID clientId, @Valid @RequestBody ReservationCreateRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return reservationService.createReservation(request, clientId, userDetails);
    }

    @GetMapping("/{reservationId}")
    public ReservationResponse getReservation(@PathVariable UUID reservationId, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return reservationService.getReservation(reservationId, userDetails);
    }

    @PatchMapping("/{reservationId}/cancel")
    public ReservationResponse cancelReservation(@PathVariable UUID reservationId, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return reservationService.cancelReservation(reservationId, userDetails);
    }
}
