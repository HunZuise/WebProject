package com.example.expensetracker.controller;

import com.example.expensetracker.dto.*;
import com.example.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) { this.service = service; }

    @GetMapping("/expenses")
    public List<ExpenseResponse> list() { return service.findAll(); }

    @GetMapping("/expenses/{id}")
    public ExpenseResponse get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping("/expenses")
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody ExpenseRequest req) {
        ExpenseResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/expenses/" + created.id())).body(created); // 201
    }

    @PutMapping("/expenses/{id}")
    public ExpenseResponse update(@PathVariable Long id, @Valid @RequestBody ExpenseRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/expenses/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping("/summary/by-category")
    public List<CategoryTotal> summary() { return service.totalsByCategory(); }
}
