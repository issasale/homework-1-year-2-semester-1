
package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class ProductService {

    private static final Map<Integer, String> products =
            new LinkedHashMap<>();

    private static int nextId = 6;

    static {
        products.put(1, "Laptop");
        products.put(2, "Phone");
        products.put(3, "Keyboard");
        products.put(4, "Mouse");
        products.put(5, "Monitor");
    }

    public static synchronized Map<Integer, String> getAll() {
        return new LinkedHashMap<>(products);
    }

    public static synchronized int addProduct(String name) {
        int id = nextId++;
        products.put(id, name);
        return id;
    }

    public static synchronized boolean exists(int id) {
        return products.containsKey(id);
    }

    public static synchronized int count() {
        return products.size();
    }
}
