package org.example.eventpro_billetterie.Service;


import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.PaymentCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.PaymentResponse;
import org.example.eventpro_billetterie.Entity.Enums.PaymentStatus;
import org.example.eventpro_billetterie.Entity.Enums.ReservationStatus;
import org.example.eventpro_billetterie.Entity.Payment;
import org.example.eventpro_billetterie.Entity.Reservation;
import org.example.eventpro_billetterie.Entity.Ticket;
import org.example.eventpro_billetterie.Exception.BusinessRuleException;
import org.example.eventpro_billetterie.Exception.ReservationNotFound;
import org.example.eventpro_billetterie.Mapper.PaymentMapper;
import org.example.eventpro_billetterie.Repository.PaymentRepository;
import org.example.eventpro_billetterie.Repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.eventpro_billetterie.Entity.User;
import org.example.eventpro_billetterie.Entity.Enums.Role;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentMapper paymentMapper;
    private final TicketService ticketService;


    @Transactional
    public PaymentResponse createPayment(PaymentCreateRequest request, CustomUserDetails userDetails) {

        User currentUser = userDetails.getUser();

        if (currentUser.getRole() != Role.CLIENT
                && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "You are not allowed to make payments"
            );
        }

        Optional<Payment> existingPayment = paymentRepository.findPaymentByIdempotencyKey(request.getIdempotencyKey());

        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();

            checkPaymentOwnership(payment, currentUser);

            if (!payment.getReservation().getId()
                    .equals(request.getReservationId())) {

                throw new BusinessRuleException(
                        "This idempotency key belongs to another reservation"
                );
            }

            return paymentMapper.toResponse(payment);
        }

        Reservation reservation = reservationRepository
                .findById(request.getReservationId())
                .orElseThrow(ReservationNotFound::new);

        if (currentUser.getRole() == Role.CLIENT
                && !reservation.getClient().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "You are not allowed to pay for this reservation"
            );
        }

        if (reservation.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new BusinessRuleException(
                    "Only pending reservations can be paid"
            );
        }

        if (!Instant.now().isBefore(reservation.getExpirationDate())) {
            throw new BusinessRuleException(
                    "This reservation has expired"
            );
        }

        Payment payment = paymentRepository.findPaymentByReservation(reservation)
                .orElseGet(() -> new Payment(
                        reservation,
                        reservation.getTotalAmount(),
                        PaymentStatus.PENDING,
                        request.getIdempotencyKey(),
                        Instant.now()
                ));

        boolean paymentSuccessful = true;

        if (paymentSuccessful) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setPaidAt(Instant.now());

            reservation.setStatus(ReservationStatus.CONFIRMED);

            ticketService.createTickets(reservation);

        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        payment.setIdempotencyKey(request.getIdempotencyKey());

        Payment savedPayment = paymentRepository.save(payment);

        return paymentMapper.toResponse(savedPayment);
    }

    private void checkPaymentOwnership(Payment payment, User currentUser) {

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (payment.getReservation().getClient().getId()
                .equals(currentUser.getId())) {
            return;
        }

        throw new AccessDeniedException(
                "You are not allowed to access this payment"
        );
    }

}
