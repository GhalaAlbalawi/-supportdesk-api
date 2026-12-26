package com.portfolio.supportdesk;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    long countByStatus(Ticket.Status status);
    long countByPriorityAndStatusNot(Ticket.Priority priority, Ticket.Status status);
}
