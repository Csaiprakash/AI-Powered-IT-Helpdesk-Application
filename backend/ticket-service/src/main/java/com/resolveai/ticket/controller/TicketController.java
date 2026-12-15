package com.resolveai.ticket.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;

import com.resolveai.ticket.service.TicketService;
import com.resolveai.ticket.dto.CreateTicketRequest;
import com.resolveai.ticket.dto.TicketResponse;
import com.resolveai.ticket.security.AuthenticatedUserUtil;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create Ticket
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

    // Retrieve Employee's Own Tickets
    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<TicketResponse>> getMyTickets(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        List<TicketResponse> response =
                ticketService.getMyTickets(userId);

        return ResponseEntity.ok(response);
    }

    // Retrieve Specific Owned Ticket
    @GetMapping("/me/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TicketResponse> getMyTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        TicketResponse response =
                ticketService.getMyTicketById(id, userId);

        return ResponseEntity.ok(response);
    }

    // Close Resolved Ticket
    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<TicketResponse> closeTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = AuthenticatedUserUtil.getUserId(jwt);

        TicketResponse response =
                ticketService.closeTicket(id, userId);

        return ResponseEntity.ok(response);
    }
}