package com.resolveai.ticket.mapper;

import org.springframework.stereotype.Component;

import com.resolveai.ticket.entity.Ticket;
import com.resolveai.ticket.dto.TicketResponse;
import com.resolveai.ticket.dto.CreateTicketRequest;

@Component
public class TicketMapper {

    public TicketResponse toTicketResponse(Ticket ticket) {

        TicketResponse response = new TicketResponse();

        response.setId(ticket.getId());
        response.setUserId(ticket.getUserId());
        response.setTitle(ticket.getTitle());
        response.setDescription(ticket.getDescription());
        response.setCategory(ticket.getCategory());
        response.setPriority(ticket.getPriority());
        response.setStatus(ticket.getStatus());
        response.setResolution(ticket.getResolution());
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setResolvedAt(ticket.getResolvedAt());

        return response;
    }

    public Ticket toTicket(CreateTicketRequest request, Long userId) {

        Ticket ticket = new Ticket();

        ticket.setUserId(userId);
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setCategory(request.getCategory());

        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }

        return ticket;
    }
}