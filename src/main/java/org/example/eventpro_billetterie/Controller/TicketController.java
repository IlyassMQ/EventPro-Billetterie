package org.example.eventpro_billetterie.Controller;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Response.TicketResponse;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Service.TicketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/client/{clientId}")
    public List<TicketResponse> getClientTickets(@PathVariable UUID clientId, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return ticketService.getClientTickets(clientId, userDetails);
    }

    @PatchMapping("/{ticketCode}/validate")
    public TicketResponse validateTicket(@PathVariable String ticketCode, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {
        return ticketService.validateTicket(ticketCode, userDetails);
    }

    @GetMapping("/organizer")
    public List<TicketResponse> getOrganizerTickets(@AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return ticketService.getOrganizerTickets(userDetails);
    }
}