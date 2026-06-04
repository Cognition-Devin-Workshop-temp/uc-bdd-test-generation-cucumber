package fr.redfroggy.bdd.restapi.order;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class OrderController {

    public static List<OrderDTO> orders = new ArrayList<>();

    private static final Set<String> VALID_STATUSES = new HashSet<>(
            Arrays.asList("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"));

    @GetMapping("/orders")
    public ResponseEntity<List<OrderDTO>> getAll(
            @RequestParam(value = "userId", required = false) String userId,
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "size", required = false, defaultValue = "20") int size) {

        List<OrderDTO> result = new ArrayList<>(orders);

        if (userId != null && !userId.isEmpty()) {
            result = result.stream()
                    .filter(o -> userId.equals(o.getUserId()))
                    .collect(Collectors.toList());
        }

        int fromIndex = page * size;
        if (fromIndex >= result.size()) {
            return ResponseEntity.ok(new ArrayList<>());
        }
        int toIndex = Math.min(fromIndex + size, result.size());
        return ResponseEntity.ok(result.subList(fromIndex, toIndex));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> get(@PathVariable("id") String id) {
        OrderDTO order = orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderDTO> addOrder(@Valid @RequestBody OrderDTO order) {
        OrderDTO existing = orders.stream()
                .filter(o -> o.getId().equals(order.getId()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            return ResponseEntity.status(409).build();
        }
        orders.add(order);
        return ResponseEntity.status(201).body(order);
    }

    @PutMapping("/orders/{id}")
    public ResponseEntity<OrderDTO> updateOrder(@Valid @RequestBody OrderDTO order, @PathVariable("id") String id) {
        OrderDTO existing = orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setUserId(order.getUserId());
        existing.setProduct(order.getProduct());
        existing.setQuantity(order.getQuantity());
        existing.setPrice(order.getPrice());
        existing.setStatus(order.getStatus());
        return ResponseEntity.ok(existing);
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(@PathVariable("id") String id,
                                                       @RequestBody Map<String, String> body) {
        OrderDTO existing = orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        String newStatus = body.get("status");
        if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
            return ResponseEntity.badRequest().build();
        }
        existing.setStatus(newStatus);
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable("id") String id) {
        OrderDTO existing = orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        orders = orders.stream()
                .filter(o -> !o.getId().equals(id))
                .collect(Collectors.toList());
        return ResponseEntity.ok().build();
    }
}
