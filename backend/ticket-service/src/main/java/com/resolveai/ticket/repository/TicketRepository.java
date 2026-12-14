package com.resolveai.ticket.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.resolveai.ticket.entity.Ticket;
import com.resolveai.ticket.enums.TicketStatus;
import com.resolveai.ticket.enums.TicketPriority;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUserId(Long userId);

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByPriority(TicketPriority priority);

    List<Ticket> findByStatusAndPriority(
            TicketStatus status, TicketPriority priority);

    Optional<Ticket> findByIdAndUserId(Long id, Long userId);

    long countByStatus(TicketStatus status);

    long countByUserId(Long userId);
}