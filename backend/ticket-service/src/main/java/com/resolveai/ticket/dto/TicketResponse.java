package com.resolveai.ticket.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

import com.resolveai.ticket.enums.TicketCategory;
import com.resolveai.ticket.enums.TicketPriority;
import com.resolveai.ticket.enums.TicketStatus;

@Getter
@Setter
@NoArgsConstructor
public class TicketResponse {

    private Long id;

    private Long userId;

    private String title;

    private String description;

    private TicketCategory category;

    private TicketPriority priority;

    private TicketStatus status;

    private String resolution;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant resolvedAt;
}