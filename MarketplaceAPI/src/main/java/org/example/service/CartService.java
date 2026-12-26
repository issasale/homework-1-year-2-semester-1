
package org.example.service;

import java.util.ArrayList;
import java.util.List;

public class CartService {

    private static final List<Integer> cart =
            new ArrayList<>();

    public static synchronized boolean addProduct(
            int productId
    ) {
        if (!ProductService.exists(productId)) {
            return false;
        }

        cart.add(productId);
        return true;
    }

    public static synchronized List<Integer> getCart() {
        return new ArrayList<>(cart);
    }

    public static synchronized boolean removeProduct(
            int productId
    ) {
        return cart.remove(Integer.valueOf(productId));
    }

    public static synchronized List<Integer> checkout() {
        List<Integer> items = new ArrayList<>(cart);

        cart.clear();

        return items;
    }
}
