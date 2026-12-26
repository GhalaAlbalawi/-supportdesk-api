package com.portfolio.supportdesk;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:supportdesk_test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TicketApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TicketRepository repository;

    @BeforeEach void clean() { repository.deleteAll(); }

    String request(String title, Ticket.Status status) throws Exception {
        return mapper.writeValueAsString(new TicketRequest(title, "Troubleshoot the issue", "Demo User", Ticket.Priority.HIGH, status));
    }

    @Test void createsReadsUpdatesAndDeletes() throws Exception {
        String body = mvc.perform(post("/api/tickets").contentType("application/json")
            .content(request("Login issue", Ticket.Status.OPEN)))
            .andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.title").value("Login issue")).andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(body).get("id").asLong();
        mvc.perform(get("/api/tickets/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OPEN"));
        mvc.perform(put("/api/tickets/" + id).contentType("application/json").content(request("Login issue", Ticket.Status.RESOLVED)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESOLVED"));
        mvc.perform(get("/api/tickets/stats")).andExpect(status().isOk()).andExpect(jsonPath("$.resolved").value(1));
        mvc.perform(delete("/api/tickets/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tickets/" + id)).andExpect(status().isNotFound());
    }

    @Test void filtersAndSearches() throws Exception {
        mvc.perform(post("/api/tickets").contentType("application/json").content(request("Login issue", Ticket.Status.OPEN))).andExpect(status().isCreated());
        mvc.perform(post("/api/tickets").contentType("application/json").content(request("Printer jam", Ticket.Status.RESOLVED))).andExpect(status().isCreated());
        mvc.perform(get("/api/tickets").param("status","OPEN").param("priority", "HIGH").param("q", "login"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].title").value("Login issue"));
        mvc.perform(get("/api/tickets").param("q", "%"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void rejectsInvalidRequests() throws Exception {
        mvc.perform(post("/api/tickets").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.title").exists());
        mvc.perform(get("/api/tickets").param("status", "INVALID"))
            .andExpect(status().isBadRequest());
    }
}
