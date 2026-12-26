package com.portfolio.supportdesk;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) { this.service = service; }

    @GetMapping
    public List<Ticket> list(
        @RequestParam(required = false) Ticket.Status status,
        @RequestParam(required = false) Ticket.Priority priority,
        @RequestParam(required = false) String q) {
        return service.list(status, priority, q);
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() { return service.stats(); }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable long id) { return service.get(id); }

    @PostMapping
    public ResponseEntity<Ticket> create(@Valid @RequestBody TicketRequest request) {
        Ticket ticket = service.create(request);
        return ResponseEntity.created(URI.create("/api/tickets/" + ticket.getId())).body(ticket);
    }

    @PutMapping("/{id}")
    public Ticket update(@PathVariable long id, @Valid @RequestBody TicketRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
