
package org.example.eventpro_billetterie.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.DTO.Request.RefundCreateRequest;
import org.example.eventpro_billetterie.DTO.Response.RefundResponse;
import org.example.eventpro_billetterie.Security.CustomUserDetails;
import org.example.eventpro_billetterie.Service.RefundService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payment/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RefundResponse createRefund(@Valid @RequestBody RefundCreateRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return refundService.createRefund(request, userDetails);
    }

    @PatchMapping("/{refundId}/approve")
    public RefundResponse approveRefund(@PathVariable UUID refundId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return refundService.approveRefund(refundId, userDetails);
    }

    @PatchMapping("/{refundId}/reject")
    public RefundResponse rejectRefund(@PathVariable UUID refundId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return refundService.rejectRefund(refundId, userDetails);
    }
}
