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

import xyz.lorcasdev.model.User;
import xyz.lorcasdev.model.dao.UserDAO;
import xyz.lorcasdev.model.enums.Role;
import xyz.lorcasdev.util.PasswordUtil;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/user")
public class UserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }

        switch (action) {
            case "list"   -> list(req, resp);
            case "detail" -> detail(req, resp);
            case "new"    -> showForm(req, resp);
            case "edit"   -> showEdit(req, resp);
            default       -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }

        switch (action) {
            case "save"   -> save(req, resp);
            case "update" -> update(req, resp);
            case "delete" -> delete(req, resp);
            default       -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("users", dao.findAll());
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
        }
        ServletHelper.forward(req, resp, "user/list");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = findUserOrError(req, resp);
            req.setAttribute("user", user);
            loadFormData(req);
            ServletHelper.forward(req, resp, "user/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/user?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletHelper.forward(req, resp, "user/form");
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = findUserOrError(req, resp);
            req.setAttribute("user", user);
            ServletHelper.forward(req, resp, "user/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/user?action=list&error=" + URLEncoder.encode("Error de BD al cargar edición: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String email = req.getParameter("email");
            String fullName = req.getParameter("fullName");
            Role role = Role.fromDb(req.getParameter("role"));
            boolean isActive = "on".equals(req.getParameter("isActive"));

            if (password == null || password.length() < 6) {
                req.setAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                loadFormData(req);
                ServletHelper.forward(req, resp, "user/form");
                return;
            }

            User existing = dao.findByUsername(username);
            if (existing != null) {
                req.setAttribute("error", "El nombre de usuario ya está en uso");
                loadFormData(req);
                ServletHelper.forward(req, resp, "user/form");
                return;
            }

            User user = new User(username, PasswordUtil.hash(password), email, fullName, role);
            user.setActive(isActive);
            dao.save(user);
            resp.sendRedirect(req.getContextPath() + "/user?action=list&msg=" + URLEncoder.encode("Usuario creado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            loadFormData(req);
            ServletHelper.forward(req, resp, "user/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al guardar: " + e.getMessage());
            loadFormData(req);
            ServletHelper.forward(req, resp, "user/form");
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = findUserOrError(req, resp);

            String newUsername = req.getParameter("username");
            if (!newUsername.equals(user.getUsername())) {
                User existing = dao.findByUsername(newUsername);
                if (existing != null) {
                    req.setAttribute("error", "El nombre de usuario ya está en uso");
                    req.setAttribute("user", user);
                    loadFormData(req);
                    ServletHelper.forward(req, resp, "user/form");
                    return;
                }
            }

            user.setUsername(newUsername);
            user.setEmail(req.getParameter("email"));
            user.setFullName(req.getParameter("fullName"));
            user.setRole(Role.fromDb(req.getParameter("role")));
            user.setActive("on".equals(req.getParameter("isActive")));
            dao.update(user);

            String newPassword = req.getParameter("password");
            if (newPassword != null && !newPassword.isEmpty()) {
                if (newPassword.length() < 6) {
                    req.setAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                    req.setAttribute("user", user);
                    loadFormData(req);
                    ServletHelper.forward(req, resp, "user/form");
                    return;
                }
                dao.updatePassword(user.getId(), PasswordUtil.hash(newPassword));
            }

            resp.sendRedirect(req.getContextPath() + "/user?action=list&msg=" + URLEncoder.encode("Usuario actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            loadFormData(req);
            ServletHelper.forward(req, resp, "user/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al actualizar: " + e.getMessage());
            loadFormData(req);
            ServletHelper.forward(req, resp, "user/form");
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = findUserOrError(req, resp);
            dao.delete(user.getId());
            resp.sendRedirect(req.getContextPath() + "/user?action=list&msg=" + URLEncoder.encode("Usuario eliminado exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/user?action=list&error=" + URLEncoder.encode("Error al eliminar usuario: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private User findUserOrError(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        User user = dao.findById(id);
        if (user == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Usuario no encontrado");
            throw new IOException("Usuario no encontrado: " + id);
        }
        return user;
    }

    private void loadFormData(HttpServletRequest req) {
        // No extra data needed for user form
    }

    private boolean isAdmin(HttpServletRequest req) {
        String role = (String) req.getSession().getAttribute("role");
        return "ADMIN".equals(role);
    }
}
