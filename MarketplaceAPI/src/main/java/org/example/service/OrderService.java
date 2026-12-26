
package org.example.service;

import java.util.ArrayList;
import java.util.List;

public class OrderService {

    public record Order(
            int id,
            List<Integer> products
    ) {}

    private static final List<Order> orders =
            new ArrayList<>();

    private static int nextId = 1;

    public static synchronized Order createOrder() {

        List<Integer> items = CartService.checkout();

        if (items.isEmpty()) {
            return null;
        }

        Order order = new Order(
                nextId++,
                List.copyOf(items)
        );

        orders.add(order);

        return order;
    }

    public static synchronized List<Order> getOrders() {
        return new ArrayList<>(orders);
    }
}
