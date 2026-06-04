package fr.redfroggy.bdd.restapi.order;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public List<Order> getAll() {
        return orderService.findAll();
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> get(@PathVariable("id") String id) {
        return orderService.findById(id)
                .map(order -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body(order))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> create(@RequestBody Order order) {
        if (orderService.existsById(order.getId())) {
            return ResponseEntity.badRequest().build();
        }
        Order created = orderService.create(order);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/orders/{id}")
    public ResponseEntity<Order> update(@RequestBody Order order, @PathVariable("id") String id) {
        if (!orderService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Order updated = orderService.update(id, order);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        if (!orderService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
