package com.example.banking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccountControllerTest {

    @Autowired
    MockMvc mvc;

    private String createJson(String number, String balance) {
        return """
                {"accountNumber":"%s","ownerName":"Sok Dara","email":"dara@example.com","balance":%s}
                """.formatted(number, balance);
    }

    @Test
    void fullCrudFlow() throws Exception {
        // CREATE
        mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content(createJson("ACC10001", "0.00")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/accounts/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // READ all + one
        mvc.perform(get("/api/accounts")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/accounts/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC10001"));

        // UPDATE
        mvc.perform(put("/api/accounts/1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ownerName":"Sok Dara Updated","email":"NEW@Example.com","status":"FROZEN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Sok Dara Updated"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.status").value("FROZEN"));

        // DELETE
        mvc.perform(delete("/api/accounts/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/accounts/1")).andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidDataReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"123","ownerName":"","email":"not-an-email","balance":-5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.accountNumber").value("Account number must look like ACC10001"))
                .andExpect(jsonPath("$.fieldErrors.ownerName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").value("Email is not valid"))
                .andExpect(jsonPath("$.fieldErrors.balance").value("Initial balance cannot be negative"));
    }

    @Test
    void duplicateAccountNumberReturns409() throws Exception {
        mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                .content(createJson("ACC10002", "100.00"))).andExpect(status().isCreated());
        mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                .content(createJson("ACC10002", "100.00"))).andExpect(status().isConflict());
    }

    @Test
    void cannotDeleteAccountWithMoney() throws Exception {
        mvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                .content(createJson("ACC10003", "50.00"))).andExpect(status().isCreated());
        mvc.perform(delete("/api/accounts/1")).andExpect(status().isBadRequest());
    }

    @Test
    void badIdsReturn400Or404() throws Exception {
        mvc.perform(get("/api/accounts/999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/accounts/-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/accounts/abc")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/accounts/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownerName\":\"Dara\",\"email\":\"d@x.com\",\"status\":\"OPEN\"}"))
                .andExpect(status().isBadRequest());
    }
}
