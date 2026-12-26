
package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/api/orders")
public class OrderServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(OrderServlet.class);

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("GET /api/orders");

        resp.setContentType("text/plain;charset=UTF-8");
        resp.setStatus(200);

        resp.getWriter().println(
                OrderService.getOrders()
        );
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("POST /api/orders");

        resp.setContentType("text/plain;charset=UTF-8");

        OrderService.Order order =
                OrderService.createOrder();

        if (order == null) {
            resp.setStatus(400);
            resp.getWriter().println("Cart is empty");
            return;
        }

        log.info("Order created: id={}", order.id());

        resp.setStatus(201);
        resp.getWriter().println(
                "Order created successfully: " + order
        );
    }
}
