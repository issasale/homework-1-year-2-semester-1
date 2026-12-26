
package org.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/api/users")
public class UserServlet extends HttpServlet {

    private static final Logger log =
            LoggerFactory.getLogger(UserServlet.class);

    @Override
    protected void service(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/plain;charset=UTF-8");

        if ("PATCH".equals(req.getMethod())) {
            handlePatch(req, resp);
        } else {
            super.service(req, resp);
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        String id = req.getParameter("id");

        log.info("GET /api/users id={}", id);

        try {
            UserService.User user =
                    UserService.getUser(Integer.parseInt(id));

            if (user == null) {
                resp.setStatus(404);
                resp.getWriter().println("User not found");
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println(user);

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid user ID");
        }
    }

    @Override
    protected void doPut(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("PUT /api/users");

        try {
            Map<String, String> params = readBody(req);

            int id = Integer.parseInt(req.getParameter("id"));
            String name = params.get("name");
            String email = params.get("email");

            log.info("PUT id={} name={} email={}",
                    id, name, email);

            if (name == null || name.isBlank()
                    || email == null || email.isBlank()) {

                resp.setStatus(400);
                resp.getWriter().println(
                        "Name and email are required"
                );
                return;
            }

            if (!UserService.updateUser(id, name, email)) {
                resp.setStatus(404);
                resp.getWriter().println("User not found");
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println("User updated");

        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid parameters");
        }
    }

    private void handlePatch(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        log.info("PATCH /api/users");

        try {
            Map<String, String> params = readBody(req);

            int id = Integer.parseInt(req.getParameter("id"));
            String status = params.get("status");

            log.info("PATCH id={} status={}", id, status);

            if (!"active".equals(status)
                    && !"blocked".equals(status)) {

                resp.setStatus(400);
                resp.getWriter().println("Invalid status");
                return;
            }

            if (!UserService.updateStatus(id, status)) {
                resp.setStatus(404);
                resp.getWriter().println("User not found");
                return;
            }

            resp.setStatus(200);
            resp.getWriter().println("Status updated");

        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            resp.getWriter().println("Invalid parameters");
        }
    }

    private Map<String, String> readBody(
            HttpServletRequest req
    ) throws IOException {

        Map<String, String> params = new HashMap<>();

        String body = req.getReader()
                .lines()
                .collect(Collectors.joining("\n"));

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                params.put(
                        URLDecoder.decode(
                                parts[0], StandardCharsets.UTF_8
                        ),
                        URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                        )
                );
            }
        }

        return params;
    }
}
