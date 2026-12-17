package com.resolveai.ticket.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.resolveai.ticket.repository.TicketRepository;
import com.resolveai.ticket.mapper.TicketMapper;
import com.resolveai.ticket.dto.CreateTicketRequest;
import com.resolveai.ticket.dto.TicketResponse;
import com.resolveai.ticket.dto.UpdateTicketRequest;
import com.resolveai.ticket.dto.TicketStatsResponse;
import com.resolveai.ticket.entity.Ticket;
import com.resolveai.ticket.enums.TicketStatus;
import com.resolveai.ticket.enums.TicketPriority;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;

    public TicketService(
            TicketRepository ticketRepository,
            TicketMapper ticketMapper) {

        this.ticketRepository = ticketRepository;
        this.ticketMapper = ticketMapper;
    }

    // ==========================================
    // EMPLOYEE OPERATIONS
    // ==========================================

    // 1. Create Ticket
    @Transactional
    public TicketResponse createTicket(
            CreateTicketRequest request, Long userId) {

        Ticket ticket = ticketMapper.toTicket(request, userId);

        Ticket savedTicket = ticketRepository.save(ticket);

        return ticketMapper.toTicketResponse(savedTicket);
    }

    // 2. Retrieve Employee's Own Tickets
    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets(Long userId) {

        return ticketRepository.findByUserId(userId)
                .stream()
                .map(ticketMapper::toTicketResponse)
                .toList();
    }

    // 3. Retrieve Specific Owned Ticket
    @Transactional(readOnly = true)
    public TicketResponse getMyTicketById(
            Long id, Long userId) {

        Ticket ticket = findOwnedTicket(id, userId);

        return ticketMapper.toTicketResponse(ticket);
    }

    // 4. Close Resolved Ticket
    @Transactional
    public TicketResponse closeTicket(
            Long id, Long userId) {

        Ticket ticket = findOwnedTicket(id, userId);

        if (ticket.getStatus() != TicketStatus.RESOLVED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only resolved tickets can be closed"
            );
        }

        ticket.setStatus(TicketStatus.CLOSED);

        Ticket updatedTicket =
                ticketRepository.saveAndFlush(ticket);

        return ticketMapper.toTicketResponse(updatedTicket);
    }

    // ==========================================
    // ADMINISTRATOR OPERATIONS
    // ==========================================

    // 5. Retrieve All Tickets
    @Transactional(readOnly = true)
    public List<TicketResponse> getAllTickets() {

        return ticketRepository.findAll()
                .stream()
                .map(ticketMapper::toTicketResponse)
                .toList();
    }

    // 6. Retrieve Specific Ticket
    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id) {

        Ticket ticket = findTicketById(id);

        return ticketMapper.toTicketResponse(ticket);
    }

    // 7. Update Ticket Status, Priority and Resolution
    @Transactional
    public TicketResponse updateTicket(
            Long id, UpdateTicketRequest request) {

        Ticket ticket = findTicketById(id);

        // Reject empty update requests
        if (request.getStatus() == null
                && request.getPriority() == null
                && request.getResolution() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one field must be provided"
            );
        }

        // Closed tickets cannot be modified
        if (ticket.getStatus() == TicketStatus.CLOSED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Closed tickets cannot be modified"
            );
        }

        // Resolution is allowed only when resolving a ticket
        if (request.getResolution() != null
                && request.getStatus() != TicketStatus.RESOLVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resolution can only be provided when resolving a ticket"
            );
        }

        // Update ticket status
        if (request.getStatus() != null) {

            validateStatusTransition(
                    ticket.getStatus(),
                    request.getStatus()
            );

            // Resolution is mandatory for RESOLVED status
            if (request.getStatus() == TicketStatus.RESOLVED) {

                if (request.getResolution() == null
                        || request.getResolution().isBlank()) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Resolution is required to resolve a ticket"
                    );
                }

                ticket.setResolution(
                        request.getResolution().trim()
                );

                ticket.setResolvedAt(Instant.now());
            }

            ticket.setStatus(request.getStatus());
        }

        // Update ticket priority
        if (request.getPriority() != null) {

            ticket.setPriority(request.getPriority());
        }

        Ticket updatedTicket =
                ticketRepository.saveAndFlush(ticket);

        return ticketMapper.toTicketResponse(updatedTicket);
    }

    // 8. Filter Tickets
    @Transactional(readOnly = true)
    public List<TicketResponse> filterTickets(
            TicketStatus status,
            TicketPriority priority) {

        List<Ticket> tickets;

        if (status != null && priority != null) {

            tickets = ticketRepository
                    .findByStatusAndPriority(status, priority);

        } else if (status != null) {

            tickets = ticketRepository.findByStatus(status);

        } else if (priority != null) {

            tickets = ticketRepository.findByPriority(priority);

        } else {

            tickets = ticketRepository.findAll();
        }

        return tickets.stream()
                .map(ticketMapper::toTicketResponse)
                .toList();
    }

    // 9. Retrieve Ticket Dashboard Statistics
    @Transactional(readOnly = true)
    public TicketStatsResponse getTicketStats() {

        long totalTickets = ticketRepository.count();

        long openTickets =
                ticketRepository.countByStatus(
                        TicketStatus.OPEN);

        long inProgressTickets =
                ticketRepository.countByStatus(
                        TicketStatus.IN_PROGRESS);

        long resolvedTickets =
                ticketRepository.countByStatus(
                        TicketStatus.RESOLVED);

        long closedTickets =
                ticketRepository.countByStatus(
                        TicketStatus.CLOSED);

        return new TicketStatsResponse(
                totalTickets,
                openTickets,
                inProgressTickets,
                resolvedTickets,
                closedTickets
        );
    }

    // ==========================================
    // PRIVATE HELPER METHODS
    // ==========================================

    // Find ticket with employee ownership validation
    private Ticket findOwnedTicket(Long id, Long userId) {

        return ticketRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ticket not found"
                        )
                );
    }

    // Find any ticket by ID for administrator operations
    private Ticket findTicketById(Long id) {

        return ticketRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ticket not found"
                        )
                );
    }

    // Validate administrator ticket status transitions
    private void validateStatusTransition(
            TicketStatus currentStatus,
            TicketStatus newStatus) {

        boolean validTransition = switch (currentStatus) {

            case OPEN ->
                    newStatus == TicketStatus.IN_PROGRESS;

            case IN_PROGRESS ->
                    newStatus == TicketStatus.RESOLVED;

            case RESOLVED, CLOSED -> false;
        };

        if (!validTransition) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid status transition from "
                            + currentStatus
                            + " to "
                            + newStatus
            );
        }
    }
}