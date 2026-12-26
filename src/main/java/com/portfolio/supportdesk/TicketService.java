package com.portfolio.supportdesk;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TicketService {
    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Ticket> list(Ticket.Status status, Ticket.Priority priority, String query) {
        Specification<Ticket> spec = (root, criteria, cb) -> cb.conjunction();
        if (status != null) spec = spec.and((root, criteria, cb) -> cb.equal(root.get("status"), status));
        if (priority != null) spec = spec.and((root, criteria, cb) -> cb.equal(root.get("priority"), priority));
        if (query != null && !query.isBlank()) {
            String needle = "%" + query.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            spec = spec.and((root, criteria, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), needle, '\\'),
                cb.like(cb.lower(root.get("description")), needle, '\\'),
                cb.like(cb.lower(root.get("requester")), needle, '\\')));
        }
        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    @Transactional(readOnly = true)
    public Ticket get(long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
    }

    public Ticket create(TicketRequest request) {
        return repository.saveAndFlush(new Ticket(request));
    }

    public Ticket update(long id, TicketRequest request) {
        Ticket ticket = get(id);
        ticket.apply(request);
        return repository.saveAndFlush(ticket);
    }

    public void delete(long id) {
        repository.delete(get(id));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> stats() {
        return Map.of("total", repository.count(),
            "open", repository.countByStatus(Ticket.Status.OPEN),
            "inProgress", repository.countByStatus(Ticket.Status.IN_PROGRESS),
            "resolved", repository.countByStatus(Ticket.Status.RESOLVED),
            "highPriorityActive", repository.countByPriorityAndStatusNot(Ticket.Priority.HIGH, Ticket.Status.RESOLVED));
    }
}
