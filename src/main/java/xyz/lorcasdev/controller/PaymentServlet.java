package xyz.lorcasdev.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.Payment;
import xyz.lorcasdev.model.dao.OrderDAO;
import xyz.lorcasdev.model.dao.OrderItemSlotDAO;
import xyz.lorcasdev.model.dao.PaymentDAO;
import xyz.lorcasdev.model.enums.OrderStatus;
import xyz.lorcasdev.model.enums.PaymentMethod;
import xyz.lorcasdev.model.enums.PaymentMilestone;
import xyz.lorcasdev.model.enums.PaymentStatus;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final PaymentDAO dao = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemSlotDAO orderItemSlotDAO = new OrderItemSlotDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        String role = (String) req.getSession().getAttribute("role");
        boolean isComercial = "COMERCIAL".equals(role);

        switch (action) {
            case "list"    -> list(req, resp);
            case "detail"  -> detail(req, resp);
            case "pay"     -> { if (isComercial) showPayForm(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "validate" -> { if (!isComercial) validate(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            default        -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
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

        String role = (String) req.getSession().getAttribute("role");
        if (!"COMERCIAL".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo usuarios comerciales pueden realizar pagos");
            return;
        }

        switch (action) {
            case "pay" -> processPayment(req, resp);
            default    -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Payment> payments = dao.findAll();
            req.setAttribute("payments", payments);
            ServletHelper.forward(req, resp, "payment/list");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
            ServletHelper.forward(req, resp, "payment/list");
        }
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int id = ServletHelper.parseIntParam(req, "id");
            Payment payment = dao.findById(id);
            if (payment == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Pago no encontrado");
                return;
            }
            req.setAttribute("payment", payment);
            ServletHelper.forward(req, resp, "payment/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/payment?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showPayForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int orderId = ServletHelper.parseIntParam(req, "orderId");
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                resp.sendRedirect(req.getContextPath() + "/payment?action=list&error=" + URLEncoder.encode("Orden no encontrada", StandardCharsets.UTF_8));
                return;
            }

            PaymentMilestone milestone = PaymentMilestone.fromDb(req.getParameter("milestone"));
            Payment existing = dao.findByOrderAndMilestone(orderId, milestone);
            if (existing != null && existing.getStatus() == PaymentStatus.PAID) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + orderId + "&error=" + URLEncoder.encode("Este pago ya fue realizado", StandardCharsets.UTF_8));
                return;
            }

            double percentage = milestone.getPercentage();
            int amount = (int) Math.round(order.getTotal() * percentage / 100.0);

            req.setAttribute("order", order);
            req.setAttribute("milestone", milestone);
            req.setAttribute("percentage", percentage);
            req.setAttribute("amount", amount);
            ServletHelper.forward(req, resp, "payment/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error de BD: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void processPayment(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int orderId = ServletHelper.parseIntParam(req, "orderId");
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                resp.sendRedirect(req.getContextPath() + "/payment?action=list&error=" + URLEncoder.encode("Orden no encontrada", StandardCharsets.UTF_8));
                return;
            }

            PaymentMilestone milestone = PaymentMilestone.fromDb(req.getParameter("milestone"));
            PaymentMethod method = PaymentMethod.fromDb(req.getParameter("paymentMethod"));

            double percentage = milestone.getPercentage();
            int amount = (int) Math.round(order.getTotal() * percentage / 100.0);

            String txRef = "TRX-" + System.currentTimeMillis();

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setQuote(order.getQuote());
            payment.setPaymentDate(LocalDateTime.now());
            payment.setAmount(amount);
            payment.setPaymentMethod(method);
            payment.setStatus(PaymentStatus.PENDING);
            payment.setMilestone(milestone);
            payment.setPercentage(percentage);
            payment.setTransactionReference(txRef);

            dao.save(payment);

            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + orderId + "&msg=" + URLEncoder.encode(
                "Pago registrado. Referencia: " + txRef + ". Esperando validación del administrador.", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try {
                int orderId = ServletHelper.parseIntParam(req, "orderId");
                Order order = orderDAO.findById(orderId);
                req.setAttribute("order", order);
                req.setAttribute("milestone", PaymentMilestone.fromDb(req.getParameter("milestone")));
            } catch (SQLException ignored) {}
            ServletHelper.forward(req, resp, "payment/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al procesar pago: " + e.getMessage());
            ServletHelper.forward(req, resp, "payment/form");
        }
    }

    private void validate(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int paymentId = ServletHelper.parseIntParam(req, "id");
            Payment payment = dao.findById(paymentId);
            if (payment == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Pago no encontrado");
                return;
            }

            PaymentStatus newStatus = PaymentStatus.fromDb(req.getParameter("status"));
            dao.updateStatus(paymentId, newStatus);

            String msg = newStatus == PaymentStatus.PAID ? "Pago validado y confirmado" : "Pago rechazado";

            if (newStatus == PaymentStatus.PAID) {
                int orderId = payment.getOrder().getId();
                boolean allDone = orderItemSlotDAO.allSlotsCompleted(orderId);
                Payment p100 = dao.findByOrderAndMilestone(orderId, PaymentMilestone.PROGRESS_100);
                boolean p100Paid = p100 != null && p100.getStatus() == PaymentStatus.PAID;

                if (allDone && p100Paid) {
                    orderDAO.updateStatus(orderId, OrderStatus.COMPLETED);
                    msg = "Pago validado. Orden #" + orderId + " completada automaticamente (todos los slots + pago 100% completados).";
                }
            }

            resp.sendRedirect(req.getContextPath() + "/payment?action=detail&id=" + paymentId + "&msg=" + URLEncoder.encode(msg, StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/payment?action=list&error=" + URLEncoder.encode("Error al validar pago: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }
}
