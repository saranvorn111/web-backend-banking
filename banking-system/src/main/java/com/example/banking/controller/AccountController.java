package com.example.banking.controller;

import com.example.banking.dto.AccountRequest;
import com.example.banking.dto.AccountResponse;
import com.example.banking.dto.AccountUpdateRequest;
import com.example.banking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    // POST /api/accounts  -> 201 Created
    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request) {
        AccountResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // GET /api/accounts  -> 200 OK
    @GetMapping
    public List<AccountResponse> findAll() {
        return service.findAll();
    }

    // GET /api/accounts/{id}  -> 200 OK or 404
    @GetMapping("/{id}")
    public AccountResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    // PUT /api/accounts/{id}  -> 200 OK, 400 or 404
    @PutMapping("/{id}")
    public AccountResponse update(@PathVariable @Positive Long id,
                                  @Valid @RequestBody AccountUpdateRequest request) {
        return service.update(id, request);
    }

    // DELETE /api/accounts/{id}  -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
