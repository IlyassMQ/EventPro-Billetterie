
package org.example.eventpro_billetterie.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.EventCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.EventResponse;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(@Valid @RequestBody EventCreateRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) {

        return eventService.createEvent(request, userDetails);
    }

    @GetMapping("/{id}")
    public EventResponse getEventById(@PathVariable UUID id) {
        return eventService.getEventById(id);
    }

    @GetMapping
    public List<EventResponse> getAllEvents() {
        return eventService.getAllEvents();
    }

    @PatchMapping("/{eventId}/publish")
    public EventResponse publishEvent(@PathVariable UUID eventId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return eventService.publishEvent(eventId, userDetails);
    }

    @PatchMapping("/{eventId}/cancel")
    public EventResponse cancelEvent(@PathVariable UUID eventId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return eventService.cancelEvent(eventId, userDetails);
    }
}
