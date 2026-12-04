package com.quickcart.customerservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer API", description = "Customer management operations")
public class CustomerController {
    private final CustomerRepository repo;

    public CustomerController(CustomerRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "Get all customers")
    public List<Customer> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public Customer get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new customer")
    public Customer create(@RequestBody Customer c) {
        return repo.save(c);
    }
}
