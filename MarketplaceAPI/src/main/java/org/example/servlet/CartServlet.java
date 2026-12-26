
package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/api/cart")
public class CartServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(CartServlet.class);

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("GET /api/cart");

        resp.setContentType("text/plain;charset=UTF-8");
        resp.setStatus(200);
        resp.getWriter().println(CartService.getCart());
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        String productId = req.getParameter("productId");

        log.info("POST /api/cart productId={}", productId);

        resp.setContentType("text/plain;charset=UTF-8");

        try {
            int id = Integer.parseInt(productId);

            if (!CartService.addProduct(id)) {
                resp.setStatus(404);
                resp.getWriter().println("Product not found");
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println("Product added to cart");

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

        String productId = req.getParameter("productId");

        log.info("DELETE /api/cart productId={}", productId);

        resp.setContentType("text/plain;charset=UTF-8");

        try {
            int id = Integer.parseInt(productId);

            if (!CartService.removeProduct(id)) {
                resp.setStatus(404);
                resp.getWriter().println(
                        "Product not found in cart"
                );
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println("Product removed");

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid product ID");
        }
    }
}
