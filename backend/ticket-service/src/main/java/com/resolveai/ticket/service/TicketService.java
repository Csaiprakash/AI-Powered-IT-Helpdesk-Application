package com.resolveai.ticket.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.resolveai.ticket.repository.TicketRepository;
import com.resolveai.ticket.mapper.TicketMapper;
import com.resolveai.ticket.dto.CreateTicketRequest;
import com.resolveai.ticket.dto.TicketResponse;
import com.resolveai.ticket.entity.Ticket;
import com.resolveai.ticket.enums.TicketStatus;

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

    // Create Ticket
    @Transactional
    public TicketResponse createTicket(
            CreateTicketRequest request, Long userId) {

        Ticket ticket = ticketMapper.toTicket(request, userId);

        Ticket savedTicket = ticketRepository.save(ticket);

        return ticketMapper.toTicketResponse(savedTicket);
    }

    // Retrieve Employee's Own Tickets
    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets(Long userId) {

        List<Ticket> tickets =
                ticketRepository.findByUserId(userId);

        return tickets.stream()
                .map(ticketMapper::toTicketResponse)
                .toList();
    }

    // Retrieve Specific Owned Ticket
    @Transactional(readOnly = true)
    public TicketResponse getMyTicketById(
            Long id, Long userId) {

        Ticket ticket = findOwnedTicket(id, userId);

        return ticketMapper.toTicketResponse(ticket);
    }

    // Close Resolved Ticket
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

    // Reusable Ownership Validation
    private Ticket findOwnedTicket(Long id, Long userId) {

        return ticketRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found"
                    )
                );
    }
}