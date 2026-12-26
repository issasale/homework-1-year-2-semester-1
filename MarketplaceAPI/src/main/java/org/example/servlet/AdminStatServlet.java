
package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.ProductService;
import org.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/api/admin/stats")
public class AdminStatServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(AdminStatServlet.class);

    private static final String ADMIN_TOKEN =
            "super-secret-key";

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        String token = req.getHeader("Admin-Token");

        log.info("GET /api/admin/stats tokenPresent={}",
                token != null);

        resp.setContentType("text/plain;charset=UTF-8");

        if (token == null) {
            log.warn("Admin token is missing");

            resp.setStatus(401);
            resp.getWriter().println("Unauthorized");
            return;
        }

        if (!ADMIN_TOKEN.equals(token)) {
            log.warn("Invalid admin token");

            resp.setStatus(403);
            resp.getWriter().println("Forbidden");
            return;
        }

        resp.setStatus(200);

        resp.getWriter().println(
                "Registered users: " + UserService.count()
        );

        resp.getWriter().println(
                "Total products: " + ProductService.count()
        );
    }
}
