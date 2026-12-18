
package org.example.eventpro_billetterie.Service;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.EventCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.EventResponse;
import org.example.eventpro_billetterie.Entity.Event;
import org.example.eventpro_billetterie.Entity.Enums.EventStatus;
import org.example.eventpro_billetterie.Entity.Organizer;
import org.example.eventpro_billetterie.Entity.User;
import org.example.eventpro_billetterie.Entity.Enums.Role;
import org.example.eventpro_billetterie.Exception.BusinessRuleException;
import org.example.eventpro_billetterie.Exception.EventNotFound;
import org.example.eventpro_billetterie.Exception.UserNotFound;
import org.example.eventpro_billetterie.Mapper.EventMapper;
import org.example.eventpro_billetterie.Repository.EventRepository;
import org.example.eventpro_billetterie.Repository.UserRepository;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventMapper eventMapper;

    @Transactional
    public EventResponse createEvent(EventCreateRequest request, CustomUserDetails userDetails) {

        User currentUser = userDetails.getUser();

        Organizer organizer;

        if (currentUser.getRole() == Role.ORGANISATEUR) {

            if (!(currentUser instanceof Organizer currentOrganizer)) {
                throw new BusinessRuleException("Invalid organizer account");
            }
            organizer = currentOrganizer;

        } else if (currentUser.getRole() == Role.ADMIN) {

            if (request.getOrganizerId() == null) {
                throw new BusinessRuleException(
                        "Organizer ID is required for admin"
                );
            }

            organizer = getOrganizer(request.getOrganizerId());

        } else {
            throw new AccessDeniedException(
                    "You are not allowed to create events"
            );
        }

        Event event = eventMapper.toEntity(request);

        event.setOrganizer(organizer);
        event.setStatus(EventStatus.DRAFT);

        Event savedEvent = eventRepository.save(event);

        return eventMapper.toResponse(savedEvent);
    }

    public EventResponse getEventById(UUID id) {
        Event event = eventRepository.findByIdAndStatus(
                id, EventStatus.PUBLISHED
        ).orElseThrow(EventNotFound::new);

        return eventMapper.toResponse(event);
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED)
                .stream()
                .map(eventMapper::toResponse)
                .toList();
    }


    @Transactional
    public EventResponse publishEvent(UUID eventId, CustomUserDetails userDetails) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(EventNotFound::new);

        checkEventPermission(event, userDetails);

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessRuleException(
                    "Only draft events can be published"
            );
        }

        event.setStatus(EventStatus.PUBLISHED);

        return eventMapper.toResponse(eventRepository.save(event));
    }



    @Transactional
    public EventResponse cancelEvent(UUID eventId, CustomUserDetails userDetails) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(EventNotFound::new);

        checkEventPermission(event, userDetails);

        if (event.getStatus() == EventStatus.CANCELED) {
            throw new BusinessRuleException(
                    "Event is already canceled"
            );
        }

        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new BusinessRuleException(
                    "Completed events cannot be canceled"
            );
        }

        event.setStatus(EventStatus.CANCELED);

        return eventMapper.toResponse(eventRepository.save(event));
    }



    private void checkEventPermission(Event event, CustomUserDetails userDetails) {

        User currentUser = userDetails.getUser();


        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.ORGANISATEUR && event.getOrganizer().getId().equals(currentUser.getId())) {
            return;
        }

        throw new AccessDeniedException(
                "You are not allowed to manage this event"
        );
    }


    public Organizer getOrganizer(UUID organizerId) {
        User user = userRepository.findById(organizerId)
                .orElseThrow(UserNotFound::new);

        if (!(user instanceof Organizer organizer)) {
            throw new IllegalArgumentException("The user is not an organizer");
        }

        return organizer;
    }
}
