package org.example.eventpro_billetterie.Service;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Response.TicketResponse;
import org.example.eventpro_billetterie.Entity.*;
import org.example.eventpro_billetterie.Entity.Enums.Role;
import org.example.eventpro_billetterie.Entity.Enums.TicketStatus;
import org.example.eventpro_billetterie.Entity.Enums.ReservationStatus;
import org.example.eventpro_billetterie.Exception.BusinessRuleException;
import org.example.eventpro_billetterie.Mapper.TicketMapper;
import org.example.eventpro_billetterie.Repository.TicketRepository;
import org.example.eventpro_billetterie.Repository.UserRepository;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final UserRepository userRepository;

    @Transactional
    public List<TicketResponse> createTickets(Reservation reservation) {

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessRuleException(
                    "Tickets can only generated for confirmed reservations"
            );
        }

        List<Ticket> tickets = new ArrayList<>();

        for (ReservationLine line : reservation.getReservationLines()) {

            for (int i = 0; i < line.getQuantity(); i++) {

                Ticket ticket = new Ticket(line, UUID.randomUUID().toString(), Instant.now(), TicketStatus.VALID);
                tickets.add(ticket);
            }
        }

        List<Ticket> savedTickets = ticketRepository.saveAll(tickets);

        return savedTickets.stream()
                .map(ticketMapper::toResponse)
                .toList();
    }


    public List<TicketResponse> getClientTickets(UUID clientId, CustomUserDetails userDetails) throws AccessDeniedException {

        User currentUser = userDetails.getUser();

        if (currentUser.getRole() != Role.CLIENT && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "You are not allowed to view these tickets"
            );
        }

        if (currentUser.getRole() == Role.CLIENT && !currentUser.getId().equals(clientId)) {
            throw new AccessDeniedException(
                    "You cannot view another client's tickets"
            );
        }


        List<Ticket> tickets = ticketRepository.findTicketsByClientId(clientId);

        return tickets.stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    @Transactional
    public TicketResponse validateTicket(String ticketCode, CustomUserDetails userDetails) throws AccessDeniedException {

        User currentUser = userDetails.getUser();

        if (currentUser.getRole() != Role.AGENT
                && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only agents and admins can validate tickets"
            );
        }

        Ticket ticket = ticketRepository.findByTicketCode(ticketCode)
                .orElseThrow(() -> new BusinessRuleException("Ticket not found"));

        if (ticket.getStatus() != TicketStatus.VALID) {
            throw new BusinessRuleException(
                    "This ticket is already used or canceled"
            );
        }

        ticket.setStatus(TicketStatus.USED);
        ticket.setUsedAt(Instant.now());

        Ticket savedTicket = ticketRepository.save(ticket);

        return ticketMapper.toResponse(savedTicket);
    }

    public List<TicketResponse> getOrganizerTickets(CustomUserDetails userDetails) throws AccessDeniedException {

        User currentUser = userDetails.getUser();

        if (currentUser.getRole() != Role.ORGANISATEUR
                && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "You are not allowed to view these tickets"
            );
        }

        List<Ticket> tickets;

        if (currentUser.getRole() == Role.ORGANISATEUR) {
            tickets = ticketRepository.findTicketsByOrganizerId(
                    currentUser.getId()
            );
        } else {
            tickets = ticketRepository.findAll();
        }

        return tickets.stream()
                .map(ticketMapper::toResponse)
                .toList();
    }


}