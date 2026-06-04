package fr.redfroggy.bdd.restapi.order;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class OrderController {

    public static List<OrderDTO> orders = new ArrayList<>();

    @GetMapping("/orders")
    public List<OrderDTO> getAll(@RequestParam(required = false) String userId,
                                  @RequestParam(required = false, defaultValue = "0") int page,
                                  @RequestParam(required = false, defaultValue = "10") int size) {
        List<OrderDTO> result = new ArrayList<>(orders);
        if (userId != null && !userId.isBlank()) {
            result = result.stream().filter(o -> o.getUserId().equals(userId)).collect(Collectors.toList());
        }
        int start = Math.min(page * size, result.size());
        int end = Math.min(start + size, result.size());
        return result.subList(start, end);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> get(@PathVariable String id) {
        return orders.stream().filter(o -> o.getId().equals(id)).findFirst()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderDTO> addOrder(@Valid @RequestBody OrderDTO order) {
        boolean exists = orders.stream().anyMatch(o -> o.getId().equals(order.getId()));
        if (exists) {
            return ResponseEntity.status(409).build();
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        orders.add(order);
        return ResponseEntity.status(201).body(order);
    }

    @PutMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> updateOrder(@PathVariable String id, @Valid @RequestBody OrderDTO order) {
        OrderDTO existing = orders.stream().filter(o -> o.getId().equals(id)).findFirst().orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setProduct(order.getProduct());
        existing.setQuantity(order.getQuantity());
        existing.setPrice(order.getPrice());
        existing.setStatus(order.getStatus());
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        boolean removed = orders.removeIf(o -> o.getId().equals(id));
        return removed ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
