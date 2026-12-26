
package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReviewService {

    public record Review(
            int id,
            int productId,
            String text
    ) {}

    private static final Map<Integer, Review> reviews =
            new LinkedHashMap<>();

    private static int nextId = 1;

    public static synchronized Review addReview(
            int productId, String text
    ) {
        if (!ProductService.exists(productId)) {
            return null;
        }

        int id = nextId++;

        Review review = new Review(
                id, productId, text
        );

        reviews.put(id, review);

        return review;
    }

    public static synchronized boolean deleteReview(
            int id
    ) {
        return reviews.remove(id) != null;
    }
}
