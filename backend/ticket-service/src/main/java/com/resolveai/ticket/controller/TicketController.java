package com.resolveai.ticket.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;

import com.resolveai.ticket.service.TicketService;
import com.resolveai.ticket.dto.CreateTicketRequest;
import com.resolveai.ticket.dto.TicketResponse;
import com.resolveai.ticket.dto.UpdateTicketRequest;
import com.resolveai.ticket.dto.TicketStatsResponse;
import com.resolveai.ticket.enums.TicketStatus;
import com.resolveai.ticket.enums.TicketPriority;
import com.resolveai.ticket.security.AuthenticatedUserUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/tickets")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // ==========================================
    // EMPLOYEE ENDPOINTS
    // ==========================================

    // 1. Create Ticket
    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        TicketResponse response =
                ticketService.createTicket(request, userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Retrieve Employee's Own Tickets
    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<TicketResponse>> getMyTickets(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        return ResponseEntity.ok(
                ticketService.getMyTickets(userId)
        );
    }

    // 3. Retrieve Specific Owned Ticket
    @GetMapping("/me/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TicketResponse> getMyTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        return ResponseEntity.ok(
                ticketService.getMyTicketById(id, userId)
        );
    }

    // 4. Close Resolved Ticket
    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TicketResponse> closeTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        return ResponseEntity.ok(
                ticketService.closeTicket(id, userId)
        );
    }

    // ==========================================
    // ADMINISTRATOR ENDPOINTS
    // ==========================================

    // 5. Retrieve All Tickets
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TicketResponse>> getAllTickets() {

        return ResponseEntity.ok(
                ticketService.getAllTickets()
        );
    }

    // 6. Retrieve Specific Ticket
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ticketService.getTicketById(id)
        );
    }

    // 7. Update Ticket Status, Priority and Resolution
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {

        return ResponseEntity.ok(
                ticketService.updateTicket(id, request)
        );
    }

    // 8. Filter Tickets
    @GetMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TicketResponse>> filterTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority) {

        return ResponseEntity.ok(
                ticketService.filterTickets(status, priority)
        );
    }

    // 9. Retrieve Ticket Dashboard Statistics
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketStatsResponse> getTicketStats() {

        return ResponseEntity.ok(
                ticketService.getTicketStats()
        );
    }
}