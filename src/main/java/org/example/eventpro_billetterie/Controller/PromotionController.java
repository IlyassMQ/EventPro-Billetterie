package org.example.eventpro_billetterie.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.PromotionCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.PromotionResponse;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Service.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping("/events/promotions")
    @ResponseStatus(HttpStatus.CREATED)
    public PromotionResponse createPromotion(@Valid @RequestBody PromotionCreateRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) throws AccessDeniedException {

        return promotionService.createPromotion(request, userDetails);
    }

    @GetMapping("/events/{eventId}/promotions")
    public List<PromotionResponse> getPromotionsByEvent(@PathVariable UUID eventId) {

        return promotionService.getPromotionsByEvent(eventId);
    }

    @GetMapping("/promotions/{promotionId}")
    public PromotionResponse getPromotionById(@PathVariable UUID promotionId) {

        return promotionService.getPromotionById(promotionId);
    }
}