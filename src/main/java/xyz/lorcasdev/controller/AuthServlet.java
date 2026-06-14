package xyz.lorcasdev.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import xyz.lorcasdev.model.User;
import xyz.lorcasdev.model.dao.UserDAO;
import xyz.lorcasdev.util.PasswordUtil;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet(urlPatterns = {"/login", "/logout", "/register"})
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        switch (path) {
            case "/login" -> showLogin(req, resp);
            case "/logout" -> logout(req, resp);
            case "/register" -> showRegister(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        switch (path) {
            case "/login" -> doLogin(req, resp);
            case "/register" -> doRegister(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletHelper.forward(req, resp, "login");
    }

    private void doLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userDAO.findByUsername(username);
            if (user != null && user.isActive() && PasswordUtil.verify(password, user.getPasswordHash())) {
                HttpSession oldSession = req.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }
                HttpSession session = req.getSession(true);
                session.setAttribute("role", user.getRole().name());
                session.setAttribute("userId", user.getId());
                session.setAttribute("fullName", user.getFullName());
                resp.sendRedirect(req.getContextPath() + "/");
            } else {
                resp.sendRedirect(req.getContextPath() + "/login?error=1&username=" + URLEncoder.encode(username != null ? username : "", StandardCharsets.UTF_8));
            }
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/login?error=1");
        }
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }

    private void showRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletHelper.forward(req, resp, "register");
    }

    private void doRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String email = req.getParameter("email");
        String fullName = req.getParameter("fullName");

        try {
            User existing = userDAO.findByUsername(username);
            if (existing != null) {
                req.setAttribute("error", "El nombre de usuario ya está en uso");
                req.setAttribute("username", username);
                req.setAttribute("email", email);
                req.setAttribute("fullName", fullName);
                ServletHelper.forward(req, resp, "register");
                return;
            }

            if (password == null || password.length() < 6) {
                req.setAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                req.setAttribute("username", username);
                req.setAttribute("email", email);
                req.setAttribute("fullName", fullName);
                ServletHelper.forward(req, resp, "register");
                return;
            }

            if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                req.setAttribute("error", "El correo electrónico no es válido");
                req.setAttribute("username", username);
                req.setAttribute("email", email);
                req.setAttribute("fullName", fullName);
                ServletHelper.forward(req, resp, "register");
                return;
            }

            User user = new User(username, PasswordUtil.hash(password), email, fullName, xyz.lorcasdev.model.enums.Role.COMERCIAL);
            userDAO.save(user);

            resp.sendRedirect(req.getContextPath() + "/login?msg=" + URLEncoder.encode("Cuenta creada exitosamente. Inicia sesión.", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            req.setAttribute("fullName", fullName);
            ServletHelper.forward(req, resp, "register");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al registrar: " + e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            req.setAttribute("fullName", fullName);
            ServletHelper.forward(req, resp, "register");
        }
    }
}
