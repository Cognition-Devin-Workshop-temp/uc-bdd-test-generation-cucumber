package fr.redfroggy.bdd.restapi.order;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private List<Order> orders = new ArrayList<>();

    public List<Order> findAll() {
        return orders;
    }

    public Optional<Order> findById(String id) {
        return orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst();
    }

    public Order create(Order order) {
        orders.add(order);
        return order;
    }

    public boolean existsById(String id) {
        return orders.stream().anyMatch(o -> o.getId().equals(id));
    }

    public Order update(String id, Order order) {
        orders.stream()
                .filter(o -> o.getId().equals(id))
                .forEach(o -> {
                    o.setCustomerName(order.getCustomerName());
                    o.setProduct(order.getProduct());
                    o.setQuantity(order.getQuantity());
                    o.setStatus(order.getStatus());
                    o.setTotalPrice(order.getTotalPrice());
                });
        return order;
    }

    public void deleteById(String id) {
        orders = orders.stream()
                .filter(o -> !o.getId().equals(id))
                .collect(Collectors.toList());
    }
}
