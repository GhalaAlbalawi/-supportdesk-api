package com.portfolio.supportdesk;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TicketRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 2000) String description,
    @NotBlank @Size(max = 100) String requester,
    @NotNull Ticket.Priority priority,
    @NotNull Ticket.Status status
) {}
