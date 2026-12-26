
package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.ReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/api/reviews")
public class ReviewServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(ReviewServlet.class);

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        req.setCharacterEncoding("UTF-8");

        String productId = req.getParameter("productId");
        String text = req.getParameter("text");

        log.info("POST /api/reviews productId={} text={}",
                productId, text);

        resp.setContentType("text/plain;charset=UTF-8");

        try {
            int id = Integer.parseInt(productId);

            if (text == null || text.isBlank()) {
                resp.setStatus(400);
                resp.getWriter().println("Review text is required");
                return;
            }

            ReviewService.Review review =
                    ReviewService.addReview(id, text);

            if (review == null) {
                resp.setStatus(404);
                resp.getWriter().println("Product not found");
                return;
            }

            resp.setStatus(201);
            resp.getWriter().println(
                    "Review created. ID: " + review.id()
            );

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid product ID");
        }
    }

    @Override
    protected void doDelete(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        String reviewId = req.getParameter("id");

        log.info("DELETE /api/reviews id={}", reviewId);

        resp.setContentType("text/plain;charset=UTF-8");

        try {
            int id = Integer.parseInt(reviewId);

            if (!ReviewService.deleteReview(id)) {
                resp.setStatus(404);
                resp.getWriter().println("Review not found");
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println("Review deleted");

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid review ID");
        }
    }
}
