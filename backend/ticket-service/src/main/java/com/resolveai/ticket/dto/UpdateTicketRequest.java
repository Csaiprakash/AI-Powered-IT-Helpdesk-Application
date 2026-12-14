package com.resolveai.ticket.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

import com.resolveai.ticket.enums.TicketStatus;
import com.resolveai.ticket.enums.TicketPriority;

@Getter
@Setter
@NoArgsConstructor
public class UpdateTicketRequest {

    private TicketStatus status;

    private TicketPriority priority;

    @Size(max = 5000, message = "Resolution must not exceed 5000 characters")
    private String resolution;
}