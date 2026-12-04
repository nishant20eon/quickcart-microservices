package com.quickcart.orderservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(
        name = "Order API",
        description = "Order creation and management operations"
)
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderRepository repo;
    private final RestClient http = RestClient.create();

    public OrderController(OrderRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "Get all orders")
    public List<PurchaseOrder> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public PurchaseOrder get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Place a new order",
            description = "Validates customer and product, calculates total, saves order and triggers notification"
    )
    public PurchaseOrder place(@RequestBody OrderRequest r) {
        if (r.quantity() == null || r.quantity() < 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be positive");
        try {
            CustomerView c = http.get().uri(System.getenv().getOrDefault("CUSTOMER_URL", "http://localhost:8081") + "/api/customers/" + r.customerId()).retrieve().body(CustomerView.class);
            ProductView p = http.get().uri(System.getenv().getOrDefault("PRODUCT_URL", "http://localhost:8082") + "/api/products/" + r.productId()).retrieve().body(ProductView.class);
            if (c == null || p == null) throw new IllegalStateException("Customer or product not found");
            if (p.stock() < r.quantity()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
            BigDecimal total = p.price().multiply(BigDecimal.valueOf(r.quantity()));
            PurchaseOrder saved = repo.save(new PurchaseOrder(c.id(), p.id(), r.quantity(), total));
            log.info("Order created: orderId={}, total={}", saved.getId(), total);
            try {
                http.post().uri(System.getenv().getOrDefault("NOTIFICATION_URL", "http://localhost:8084") + "/api/notifications")
                        .body(new NotificationRequest(saved.getId(), c.email(), "Order confirmed", "Your order total is " + total)).retrieve().toBodilessEntity();
            } catch (Exception ex) {
                log.warn("Notification call failed for orderId={}", saved.getId(), ex);
            }
            return saved;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Customer or product service unavailable / record not found", ex);
        }
    }

    record OrderRequest(Long customerId, Long productId, Integer quantity) {
    }

    record CustomerView(Long id, String name, String email) {
    }

    record ProductView(Long id, String name, BigDecimal price, Integer stock) {
    }

    record NotificationRequest(Long orderId, String recipient, String subject, String message) {
    }
}
