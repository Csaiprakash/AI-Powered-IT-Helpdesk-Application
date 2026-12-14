package com.resolveai.ticket.service;

import org.springframework.stereotype.Service;

import com.resolveai.ticket.repository.TicketRepository;
import com.resolveai.ticket.mapper.TicketMapper;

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
}