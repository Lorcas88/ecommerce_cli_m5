package xyz.lorcasdev.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import xyz.lorcasdev.model.Customer;
import xyz.lorcasdev.model.dao.CustomerDAO;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/customer")
public class CustomerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CustomerDAO dao = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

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
            String role = (String) req.getSession().getAttribute("role");
            List<Customer> customers;
            if ("ADMIN".equals(role)) {
                customers = dao.findAll();
            } else {
                int userId = (int) req.getSession().getAttribute("userId");
                Customer myCustomer = dao.findByUserId(userId);
                customers = new java.util.ArrayList<>();
                if (myCustomer != null) customers.add(myCustomer);
            }
            req.setAttribute("customers", customers);
            ServletHelper.forward(req, resp, "customer/list");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
            ServletHelper.forward(req, resp, "customer/list");
        }
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Customer customer = findCustomerOrError(req, resp);
            String role = (String) req.getSession().getAttribute("role");
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                if (customer.getUserId() != userId) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("No tienes permiso para ver este cliente", StandardCharsets.UTF_8));
                    return;
                }
            }
            req.setAttribute("customer", customer);
            ServletHelper.forward(req, resp, "customer/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("COMERCIAL".equals(role)) {
            int userId = (int) req.getSession().getAttribute("userId");
            try {
                if (dao.countByUserId(userId) > 0) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("Ya tienes un cliente registrado", StandardCharsets.UTF_8));
                    return;
                }
            } catch (SQLException e) {
                req.setAttribute("error", "Error al verificar cliente: " + e.getMessage());
            }
        }
        ServletHelper.forward(req, resp, "customer/form");
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Customer customer = findCustomerOrError(req, resp);
            String role = (String) req.getSession().getAttribute("role");
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                if (customer.getUserId() != userId) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("No tienes permiso para editar este cliente", StandardCharsets.UTF_8));
                    return;
                }
            }
            req.setAttribute("customer", customer);
            ServletHelper.forward(req, resp, "customer/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("Error de BD al cargar edición: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String role = (String) req.getSession().getAttribute("role");

            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                if (dao.countByUserId(userId) > 0) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("Ya tienes un cliente registrado", StandardCharsets.UTF_8));
                    return;
                }
            }

            Customer customer = new Customer(
                req.getParameter("companyName"),
                req.getParameter("phone"),
                req.getParameter("address")
            );

            if ("COMERCIAL".equals(role)) {
                customer.setUserId((int) req.getSession().getAttribute("userId"));
            }

            dao.save(customer);
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&msg=" + URLEncoder.encode("Cliente creado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "customer/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al guardar: " + e.getMessage());
            ServletHelper.forward(req, resp, "customer/form");
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Customer customer = findCustomerOrError(req, resp);
            String role = (String) req.getSession().getAttribute("role");
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                if (customer.getUserId() != userId) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("No tienes permiso para editar este cliente", StandardCharsets.UTF_8));
                    return;
                }
            }
            customer.setCompanyName(req.getParameter("companyName"));
            customer.setPhone(req.getParameter("phone"));
            customer.setAddress(req.getParameter("address"));

            dao.update(customer);
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&msg=" + URLEncoder.encode("Cliente actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "customer/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al actualizar: " + e.getMessage());
            ServletHelper.forward(req, resp, "customer/form");
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Customer customer = findCustomerOrError(req, resp);
            String role = (String) req.getSession().getAttribute("role");
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                if (customer.getUserId() != userId) {
                    resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode("No tienes permiso para eliminar este cliente", StandardCharsets.UTF_8));
                    return;
                }
            }
            dao.delete(customer.getId());
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&msg=" + URLEncoder.encode("Cliente eliminado exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            String errorMsg;
            if (e.getMessage() != null && e.getMessage().contains("fk_quotes_customer")) {
                errorMsg = "No se puede eliminar: este cliente tiene cotizaciones asociadas.";
            } else {
                errorMsg = "Error al eliminar el cliente: " + e.getMessage();
            }
            resp.sendRedirect(req.getContextPath() + "/customer?action=list&error=" + URLEncoder.encode(errorMsg, StandardCharsets.UTF_8));
        }
    }

    private Customer findCustomerOrError(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        Customer customer = dao.findById(id);
        if (customer == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Cliente no encontrado");
            throw new IOException("Cliente no encontrado: " + id);
        }
        return customer;
    }
}
