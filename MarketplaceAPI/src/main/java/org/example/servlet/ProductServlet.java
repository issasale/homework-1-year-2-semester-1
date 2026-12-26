
package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/api/products")
public class ProductServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(ProductServlet.class);

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("GET /api/products");

        resp.setContentType("text/plain;charset=UTF-8");
        resp.setStatus(HttpServletResponse.SC_OK);

        for (var entry : ProductService.getAll().entrySet()) {
            resp.getWriter().println(
                    entry.getKey() + ": " + entry.getValue()
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");

        log.info("POST /api/products name={}", name);

        resp.setContentType("text/plain;charset=UTF-8");

        if (name == null || name.isBlank()) {
            resp.setStatus(
                    HttpServletResponse.SC_BAD_REQUEST
            );

            resp.getWriter().println(
                    "Product name is required"
            );

            return;
        }

        int id = ProductService.addProduct(name.trim());

        resp.setStatus(HttpServletResponse.SC_CREATED);

        resp.getWriter().println(
                "Product created successfully. ID: " + id
        );
    }
}
