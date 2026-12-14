package com.resolveai.ticket.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.resolveai.ticket.service.TicketService;
import java.util.Map;
import java.util.HashMap;



@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {

        this.ticketService = ticketService;
    }

    
}