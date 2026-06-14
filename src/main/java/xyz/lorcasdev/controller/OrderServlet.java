package xyz.lorcasdev.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import xyz.lorcasdev.model.Customer;
import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.OrderItem;
import xyz.lorcasdev.model.OrderItemSlot;
import xyz.lorcasdev.model.dao.CustomerDAO;
import xyz.lorcasdev.model.dao.OrderDAO;
import xyz.lorcasdev.model.dao.OrderItemDAO;
import xyz.lorcasdev.model.dao.OrderItemSlotDAO;
import xyz.lorcasdev.model.dao.PaymentDAO;
import xyz.lorcasdev.model.enums.OrderStatus;
import xyz.lorcasdev.model.enums.PaymentMilestone;
import xyz.lorcasdev.model.enums.PaymentStatus;
import xyz.lorcasdev.util.DatabaseConfig;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final double MAX_HOURS_PER_DAY = 8.0;

    private final OrderDAO dao = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final OrderItemSlotDAO orderItemSlotDAO = new OrderItemSlotDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        String role = (String) req.getSession().getAttribute("role");
        boolean isAdmin = "ADMIN".equals(role);

        switch (action) {
            case "list"          -> list(req, resp);
            case "detail"        -> detail(req, resp);
            case "panel"         -> panel(req, resp);
            case "confirm"       -> { if (isAdmin) confirm(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "assign"        -> { if (isAdmin) showAssignForm(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "specificSlot"  -> { if (isAdmin) showSpecificSlot(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "cancel"        -> { if (isAdmin) cancel(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "complete"      -> { if (isAdmin) complete(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            default              -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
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
        boolean isAdmin = "ADMIN".equals(role);

        switch (action) {
            case "confirmAssign"      -> { if (isAdmin) confirmAssign(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "processSpecificSlot" -> { if (isAdmin) processSpecificSlot(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            case "updateProgress"     -> { if (isAdmin) updateProgress(req, resp); else resp.sendError(HttpServletResponse.SC_FORBIDDEN); }
            default                   -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String role = (String) req.getSession().getAttribute("role");
            List<Order> orders;
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                orders = dao.findByUserId(userId);
            } else {
                orders = dao.findAll();
            }

            List<Integer> orderIds = new ArrayList<>();
            for (Order o : orders) orderIds.add(o.getId());
            Map<Integer, Double> totalHoursMap = dao.findTotalHoursByOrderIds(orderIds);

            req.setAttribute("orders", orders);
            req.setAttribute("totalHoursMap", totalHoursMap);
            ServletHelper.forward(req, resp, "order/list");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
            ServletHelper.forward(req, resp, "order/list");
        }
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            req.setAttribute("order", order);

            List<OrderItem> items = orderItemDAO.findEnrichedByOrderId(order.getId());
            req.setAttribute("orderItems", items);

            double totalHours = 0;
            for (OrderItem item : items) {
                totalHours += item.getEstimatedHours();
            }
            req.setAttribute("totalHours", totalHours);

            req.setAttribute("payments", paymentDAO.findByOrderId(order.getId()));

            List<OrderItemSlot> slotAssignments = orderItemSlotDAO.findByOrderId(order.getId());
            req.setAttribute("slotAssignments", slotAssignments);

            double assignedHours = 0;
            double completedHours = 0;
            for (OrderItemSlot ois : slotAssignments) {
                assignedHours += ois.getAssignedHours();
                completedHours += ois.getCompletedHours();
            }
            req.setAttribute("assignedHours", assignedHours);
            req.setAttribute("completedHours", completedHours);
            req.setAttribute("remainingHours", totalHours - assignedHours);

            double completedPercentage = totalHours > 0 ? (completedHours / totalHours) * 100 : 0;
            req.setAttribute("completedPercentage", completedPercentage);

            xyz.lorcasdev.model.Payment initialPayment = paymentDAO.findByOrderAndMilestone(order.getId(), PaymentMilestone.INITIAL);
            boolean hasInitialPaid = initialPayment != null && initialPayment.getStatus() == PaymentStatus.PAID;
            boolean hasInitialExists = initialPayment != null;
            boolean hasInitialFailed = initialPayment != null && initialPayment.getStatus() == PaymentStatus.FAILED;

            xyz.lorcasdev.model.Payment p50 = paymentDAO.findByOrderAndMilestone(order.getId(), PaymentMilestone.PROGRESS_50);
            boolean hasProgress50Paid = p50 != null && p50.getStatus() == PaymentStatus.PAID;
            boolean hasProgress50Exists = p50 != null;
            boolean hasProgress50Failed = p50 != null && p50.getStatus() == PaymentStatus.FAILED;

            xyz.lorcasdev.model.Payment p100 = paymentDAO.findByOrderAndMilestone(order.getId(), PaymentMilestone.PROGRESS_100);
            boolean hasProgress100Paid = p100 != null && p100.getStatus() == PaymentStatus.PAID;
            boolean hasProgress100Exists = p100 != null;
            boolean hasProgress100Failed = p100 != null && p100.getStatus() == PaymentStatus.FAILED;

            boolean allSlotsCompleted = orderItemSlotDAO.allSlotsCompleted(order.getId());

            req.setAttribute("hasInitialPaid", hasInitialPaid);
            req.setAttribute("hasInitialExists", hasInitialExists);
            req.setAttribute("hasInitialFailed", hasInitialFailed);
            req.setAttribute("hasProgress50Paid", hasProgress50Paid);
            req.setAttribute("hasProgress50Exists", hasProgress50Exists);
            req.setAttribute("hasProgress50Failed", hasProgress50Failed);
            req.setAttribute("hasProgress100Paid", hasProgress100Paid);
            req.setAttribute("hasProgress100Exists", hasProgress100Exists);
            req.setAttribute("hasProgress100Failed", hasProgress100Failed);
            req.setAttribute("allSlotsCompleted", allSlotsCompleted);

            ServletHelper.forward(req, resp, "order/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void confirm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.PENDING) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden confirmar órdenes pendientes", StandardCharsets.UTF_8));
                return;
            }

            xyz.lorcasdev.model.Payment initialPayment = paymentDAO.findByOrderAndMilestone(order.getId(), PaymentMilestone.INITIAL);
            if (initialPayment == null || initialPayment.getStatus() != PaymentStatus.PAID) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Se requiere el pago inicial (30%) para confirmar la orden", StandardCharsets.UTF_8));
                return;
            }

            dao.updateStatus(order.getId(), OrderStatus.CONFIRMED);
            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Orden confirmada. Ahora puede asignar slots de trabajo.", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error al confirmar orden: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showAssignForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.IN_PROGRESS) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden asignar órdenes confirmadas o en progreso", StandardCharsets.UTF_8));
                return;
            }

            List<OrderItem> items = orderItemDAO.findEnrichedByOrderId(order.getId());
            if (items.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("La orden no tiene ítems para asignar", StandardCharsets.UTF_8));
                return;
            }

            Map<Integer, Double> alreadyAssigned = getAlreadyAssignedMap(order.getId());

            double totalHoursNeeded = 0;
            for (OrderItem item : items) {
                totalHoursNeeded += item.getEstimatedHours() - alreadyAssigned.getOrDefault(item.getId(), 0.0);
            }

            if (totalHoursNeeded <= 0) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Ya se asignaron todas las horas", StandardCharsets.UTF_8));
                return;
            }

            LocalDate startDate = LocalDate.now();
            List<LocalDate> availableDates = orderItemSlotDAO.findAvailableDates(startDate, startDate.plusDays(365));
            List<AssignmentPreview> preview = computeAutoAssignment(items, availableDates, alreadyAssigned);

            if (preview.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("No hay fechas disponibles con capacidad", StandardCharsets.UTF_8));
                return;
            }

            req.setAttribute("order", order);
            req.setAttribute("totalHoursNeeded", totalHoursNeeded);
            req.setAttribute("startDate", startDate);
            req.setAttribute("preview", preview);
            req.setAttribute("estimatedEndDate", computeEstimatedEnd(preview));

            ServletHelper.forward(req, resp, "order/assign");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error de BD al cargar formulario de asignación: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void confirmAssign(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.IN_PROGRESS) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden asignar órdenes confirmadas o en progreso", StandardCharsets.UTF_8));
                return;
            }

            List<OrderItem> items = orderItemDAO.findEnrichedByOrderId(order.getId());
            if (items.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("La orden no tiene ítems para asignar", StandardCharsets.UTF_8));
                return;
            }

            Map<Integer, Double> alreadyAssigned = getAlreadyAssignedMap(order.getId());
            LocalDate startDate = LocalDate.now();
            List<LocalDate> availableDates = orderItemSlotDAO.findAvailableDates(startDate, startDate.plusDays(365));
            List<AssignmentPreview> preview = computeAutoAssignment(items, availableDates, alreadyAssigned);

            if (preview.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Ya se asignaron todas las horas", StandardCharsets.UTF_8));
                return;
            }

            for (AssignmentPreview ap : preview) {
                OrderItemSlot ois = new OrderItemSlot();
                ois.setOrderItem(ap.orderItem);
                ois.setSlotDate(ap.slotDate);
                ois.setAssignedHours(ap.assignedHours);
                orderItemSlotDAO.save(ois);
            }

            LocalDate estimatedEnd = computeEstimatedEnd(preview);
            order.setStartDate(startDate.atStartOfDay());
            order.setEstimatedDeliveryDate(estimatedEnd.atStartOfDay());
            dao.update(order);

            if (order.getStatus() == OrderStatus.CONFIRMED) {
                dao.updateStatus(order.getId(), OrderStatus.IN_PROGRESS);
            }

            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Slots asignados correctamente. Orden en progreso.", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error al asignar slots: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showSpecificSlot(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.IN_PROGRESS) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden asignar órdenes confirmadas o en progreso", StandardCharsets.UTF_8));
                return;
            }

            List<OrderItem> items = orderItemDAO.findEnrichedByOrderId(order.getId());
            if (items.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("La orden no tiene ítems para asignar", StandardCharsets.UTF_8));
                return;
            }

            Map<Integer, Double> alreadyAssigned = getAlreadyAssignedMap(order.getId());
            Map<Integer, Double> itemRemaining = new LinkedHashMap<>();
            for (OrderItem item : items) {
                double rem = item.getEstimatedHours() - alreadyAssigned.getOrDefault(item.getId(), 0.0);
                if (rem > 0) itemRemaining.put(item.getId(), rem);
            }

            if (itemRemaining.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Ya se asignaron todas las horas", StandardCharsets.UTF_8));
                return;
            }

            LocalDate today = LocalDate.now();
            Map<LocalDate, Double> availableDates = orderItemSlotDAO.findAvailableDatesWithCapacity(today, today.plusDays(365));

            req.setAttribute("order", order);
            req.setAttribute("orderItems", items);
            req.setAttribute("itemRemaining", itemRemaining);
            req.setAttribute("availableDates", availableDates);

            ServletHelper.forward(req, resp, "order/specific-slot");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error de BD al cargar formulario: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void processSpecificSlot(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.IN_PROGRESS) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden asignar órdenes confirmadas o en progreso", StandardCharsets.UTF_8));
                return;
            }

            int orderItemId = ServletHelper.parseIntParam(req, "orderItemId");
            LocalDate slotDate = LocalDate.parse(req.getParameter("slotDate"));
            double hours = ServletHelper.parseDoubleParam(req, "hours");

            OrderItem orderItem = orderItemDAO.findById(orderItemId);
            if (orderItem == null || orderItem.getOrder().getId() != order.getId()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Ítem no válido", StandardCharsets.UTF_8));
                return;
            }

            if (hours <= 0) {
                resp.sendRedirect(req.getContextPath() + "/order?action=specificSlot&id=" + order.getId() + "&error=" + URLEncoder.encode("Las horas deben ser mayores a 0", StandardCharsets.UTF_8));
                return;
            }

            double dateCapacity = MAX_HOURS_PER_DAY - orderItemSlotDAO.sumHoursByDate(slotDate);
            if (hours > dateCapacity) {
                resp.sendRedirect(req.getContextPath() + "/order?action=specificSlot&id=" + order.getId() + "&error=" + URLEncoder.encode("No hay suficiente capacidad el " + slotDate + " (disponible: " + String.format("%.1f", dateCapacity) + "h)", StandardCharsets.UTF_8));
                return;
            }

            Map<Integer, Double> alreadyAssigned = getAlreadyAssignedMap(order.getId());
            double itemRemaining = orderItem.getEstimatedHours() - alreadyAssigned.getOrDefault(orderItemId, 0.0);
            if (hours > itemRemaining) {
                resp.sendRedirect(req.getContextPath() + "/order?action=specificSlot&id=" + order.getId() + "&error=" + URLEncoder.encode("Horas exceden las necesarias para este ítem (restante: " + String.format("%.1f", itemRemaining) + "h)", StandardCharsets.UTF_8));
                return;
            }

            OrderItemSlot ois = new OrderItemSlot();
            ois.setOrderItem(orderItem);
            ois.setSlotDate(slotDate);
            ois.setAssignedHours(hours);
            orderItemSlotDAO.save(ois);

            if (order.getStatus() == OrderStatus.CONFIRMED) {
                dao.updateStatus(order.getId(), OrderStatus.IN_PROGRESS);
                updateOrderDates(order, orderItemSlotDAO);
            }

            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Slot asignado: " + hours + "h el " + slotDate, StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error al asignar slot: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private Map<Integer, Double> getAlreadyAssignedMap(int orderId) throws SQLException {
        List<OrderItemSlot> existing = orderItemSlotDAO.findByOrderId(orderId);
        Map<Integer, Double> map = new LinkedHashMap<>();
        for (OrderItemSlot e : existing) {
            map.merge(e.getOrderItem().getId(), e.getAssignedHours(), Double::sum);
        }
        return map;
    }

    private List<AssignmentPreview> computeAutoAssignment(List<OrderItem> items, List<LocalDate> availableDates, Map<Integer, Double> alreadyAssigned) {
        List<AssignmentPreview> preview = new ArrayList<>();
        if (availableDates.isEmpty()) return preview;

        int dateIndex = 0;
        double dateUsed = 0;

        for (OrderItem item : items) {
            double hoursLeft = item.getEstimatedHours() - alreadyAssigned.getOrDefault(item.getId(), 0.0);

            while (hoursLeft > 0 && dateIndex < availableDates.size()) {
                LocalDate currentDate = availableDates.get(dateIndex);
                double dateCapacity = MAX_HOURS_PER_DAY - dateUsed;
                double canAssign = Math.min(dateCapacity, hoursLeft);

                if (canAssign <= 0) {
                    dateIndex++;
                    dateUsed = 0;
                    continue;
                }

                preview.add(new AssignmentPreview(
                    item.getId(),
                    item,
                    currentDate,
                    Math.round(canAssign * 100.0) / 100.0
                ));

                hoursLeft -= canAssign;
                dateUsed += canAssign;

                if (dateUsed >= MAX_HOURS_PER_DAY) {
                    dateIndex++;
                    dateUsed = 0;
                }
            }

            if (hoursLeft > 0) break;
        }

        return preview;
    }

    private LocalDate computeEstimatedEnd(List<AssignmentPreview> preview) {
        LocalDate lastDate = null;
        for (AssignmentPreview ap : preview) {
            if (lastDate == null || ap.slotDate.isAfter(lastDate)) {
                lastDate = ap.slotDate;
            }
        }
        return lastDate;
    }

    private void updateOrderDates(Order order, OrderItemSlotDAO dao) throws SQLException {
        List<OrderItemSlot> slots = dao.findByOrderId(order.getId());
        LocalDate earliest = null;
        LocalDate latest = null;
        for (OrderItemSlot s : slots) {
            if (earliest == null || s.getSlotDate().isBefore(earliest)) earliest = s.getSlotDate();
            if (latest == null || s.getSlotDate().isAfter(latest)) latest = s.getSlotDate();
        }
        if (earliest != null) order.setStartDate(earliest.atStartOfDay());
        if (latest != null) order.setEstimatedDeliveryDate(latest.atStartOfDay());
        this.dao.update(order);
    }

    private void cancel(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("No se puede cancelar una orden completada o ya cancelada", StandardCharsets.UTF_8));
                return;
            }

            try (Connection con = DatabaseConfig.getInstance().getConexion()) {
                con.setAutoCommit(false);
                try {
                    orderItemSlotDAO.deleteByOrderId(con, order.getId());
                    dao.updateStatus(con, order.getId(), OrderStatus.CANCELLED);

                    List<xyz.lorcasdev.model.Payment> payments = paymentDAO.findByOrderId(order.getId());
                    for (xyz.lorcasdev.model.Payment p : payments) {
                        if (p.getStatus() == PaymentStatus.PAID) {
                            paymentDAO.updateStatus(con, p.getId(), PaymentStatus.REFUNDED);
                        }
                    }

                    con.commit();
                } catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            }

            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Orden cancelada. Pagos pagados marcados como reembolsados.", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error al cancelar orden: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void complete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Order order = findOrderOrError(req, resp);
            if (order.getStatus() != OrderStatus.IN_PROGRESS) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Solo se pueden completar órdenes en progreso", StandardCharsets.UTF_8));
                return;
            }

            xyz.lorcasdev.model.Payment progress100 = paymentDAO.findByOrderAndMilestone(order.getId(), PaymentMilestone.PROGRESS_100);
            if (progress100 == null || progress100.getStatus() != PaymentStatus.PAID) {
                resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&error=" + URLEncoder.encode("Se requiere el pago del 100% para completar la orden", StandardCharsets.UTF_8));
                return;
            }

            dao.updateStatus(order.getId(), OrderStatus.COMPLETED);
            resp.sendRedirect(req.getContextPath() + "/order?action=detail&id=" + order.getId() + "&msg=" + URLEncoder.encode("Orden completada exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=list&error=" + URLEncoder.encode("Error al completar orden: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void panel(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String role = (String) req.getSession().getAttribute("role");
            List<Order> orders;
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                orders = dao.findByUserId(userId);
            } else {
                orders = dao.findAll();
            }

            List<Order> inProgressOrders = new ArrayList<>();
            for (Order o : orders) {
                if (o.getStatus() == OrderStatus.IN_PROGRESS) {
                    inProgressOrders.add(o);
                }
            }

            Map<Integer, List<OrderItemSlot>> slotsByOrder = new LinkedHashMap<>();
            Map<Integer, Double> totalHoursByOrder = new LinkedHashMap<>();
            Map<Integer, Double> completedHoursByOrder = new LinkedHashMap<>();
            Map<Integer, Double> completedPercentageByOrder = new LinkedHashMap<>();
            Map<Integer, Boolean> hasProgress50PaidByOrder = new LinkedHashMap<>();
            Map<Integer, Boolean> hasProgress100PaidByOrder = new LinkedHashMap<>();
            Map<Integer, Boolean> canProgressByOrder = new LinkedHashMap<>();

            List<Integer> customerIds = new ArrayList<>();
            for (Order o : inProgressOrders) {
                if (!customerIds.contains(o.getCustomer().getId())) {
                    customerIds.add(o.getCustomer().getId());
                }
            }
            Map<Integer, Customer> customerCache = customerDAO.findByIds(customerIds);

            for (Order o : inProgressOrders) {
                List<OrderItemSlot> slots = orderItemSlotDAO.findEnrichedByOrderId(o.getId());
                slotsByOrder.put(o.getId(), slots);

                List<OrderItem> orderItems = orderItemDAO.findEnrichedByOrderId(o.getId());
                double totalHours = 0;
                for (OrderItem oi : orderItems) {
                    totalHours += oi.getEstimatedHours();
                }
                double completedHours = 0;
                for (OrderItemSlot s : slots) {
                    completedHours += s.getCompletedHours();
                }
                totalHoursByOrder.put(o.getId(), totalHours);
                completedHoursByOrder.put(o.getId(), completedHours);

                double pct = totalHours > 0 ? (completedHours / totalHours) * 100 : 0;
                completedPercentageByOrder.put(o.getId(), pct);

                xyz.lorcasdev.model.Payment p50 = paymentDAO.findByOrderAndMilestone(o.getId(), PaymentMilestone.PROGRESS_50);
                boolean p50Paid = p50 != null && p50.getStatus() == PaymentStatus.PAID;
                hasProgress50PaidByOrder.put(o.getId(), p50Paid);

                xyz.lorcasdev.model.Payment p100 = paymentDAO.findByOrderAndMilestone(o.getId(), PaymentMilestone.PROGRESS_100);
                boolean p100Paid = p100 != null && p100.getStatus() == PaymentStatus.PAID;
                hasProgress100PaidByOrder.put(o.getId(), p100Paid);

                boolean canProgress = true;
                if (pct > 60 && !p50Paid) canProgress = false;
                if (pct > 95 && !p100Paid) canProgress = false;
                canProgressByOrder.put(o.getId(), canProgress);
            }

            req.setAttribute("inProgressOrders", inProgressOrders);
            req.setAttribute("slotsByOrder", slotsByOrder);
            req.setAttribute("totalHoursByOrder", totalHoursByOrder);
            req.setAttribute("completedHoursByOrder", completedHoursByOrder);
            req.setAttribute("completedPercentageByOrder", completedPercentageByOrder);
            req.setAttribute("hasProgress50PaidByOrder", hasProgress50PaidByOrder);
            req.setAttribute("hasProgress100PaidByOrder", hasProgress100PaidByOrder);
            req.setAttribute("canProgressByOrder", canProgressByOrder);
            req.setAttribute("customerCache", customerCache);
            req.setAttribute("panelRole", role);
            ServletHelper.forward(req, resp, "order/panel");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al cargar panel: " + e.getMessage());
            ServletHelper.forward(req, resp, "order/panel");
        }
    }

    private void updateProgress(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int slotAssignmentId = ServletHelper.parseIntParam(req, "slotAssignmentId");
            double completedHours = ServletHelper.parseDoubleParam(req, "completedHours");
            int userId = (int) req.getSession().getAttribute("userId");

            OrderItemSlot ois = orderItemSlotDAO.findById(slotAssignmentId);
            if (ois == null) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Asignación no encontrada", StandardCharsets.UTF_8));
                return;
            }

            if (completedHours > ois.getAssignedHours()) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Las horas completadas no pueden exceder las horas asignadas", StandardCharsets.UTF_8));
                return;
            }

            if (completedHours < 0) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Las horas completadas no pueden ser negativas", StandardCharsets.UTF_8));
                return;
            }

            OrderItem oi = orderItemDAO.findById(ois.getOrderItem().getId());
            int orderId = oi.getOrder().getId();

            List<OrderItem> orderItems = orderItemDAO.findEnrichedByOrderId(orderId);
            double totalHours = 0;
            for (OrderItem item : orderItems) {
                totalHours += item.getEstimatedHours();
            }

            List<OrderItemSlot> allSlots = orderItemSlotDAO.findByOrderId(orderId);
            double currentCompleted = 0;
            for (OrderItemSlot s : allSlots) {
                if (s.getId() != slotAssignmentId) {
                    currentCompleted += s.getCompletedHours();
                }
            }
            double newTotalCompleted = currentCompleted + completedHours;
            double newPercentage = totalHours > 0 ? (newTotalCompleted / totalHours) * 100 : 0;

            xyz.lorcasdev.model.Payment initialPayment = paymentDAO.findByOrderAndMilestone(orderId, PaymentMilestone.INITIAL);
            boolean initialPaid = initialPayment != null && initialPayment.getStatus() == PaymentStatus.PAID;
            if (!initialPaid) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("No se puede registrar avance sin el pago inicial confirmado", StandardCharsets.UTF_8));
                return;
            }

            xyz.lorcasdev.model.Payment p50 = paymentDAO.findByOrderAndMilestone(orderId, PaymentMilestone.PROGRESS_50);
            boolean p50Paid = p50 != null && p50.getStatus() == PaymentStatus.PAID;
            if (newPercentage > 60 && !p50Paid) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Pague el avance del 50% para continuar consumiendo slots (ventana de pago: 45% - 60%)", StandardCharsets.UTF_8));
                return;
            }

            xyz.lorcasdev.model.Payment p100 = paymentDAO.findByOrderAndMilestone(orderId, PaymentMilestone.PROGRESS_100);
            boolean p100Paid = p100 != null && p100.getStatus() == PaymentStatus.PAID;
            if (newPercentage > 95 && !p100Paid) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Pague el saldo final para continuar consumiendo slots (ventana de pago: 85% - 95%)", StandardCharsets.UTF_8));
                return;
            }

            orderItemSlotDAO.updateProgress(slotAssignmentId, completedHours, userId);

            boolean allDone = orderItemSlotDAO.allSlotsCompleted(orderId);

            if (allDone && p100Paid) {
                dao.updateStatus(orderId, OrderStatus.COMPLETED);
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&msg=" + URLEncoder.encode("Progreso actualizado. Orden #" + orderId + " completada automáticamente (horas + pago).", StandardCharsets.UTF_8));
            } else if (allDone) {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&msg=" + URLEncoder.encode("Progreso actualizado. Todas las horas completadas, pero falta el pago del 100% para completar la orden.", StandardCharsets.UTF_8));
            } else {
                resp.sendRedirect(req.getContextPath() + "/order?action=panel&msg=" + URLEncoder.encode("Progreso actualizado exitosamente", StandardCharsets.UTF_8));
            }
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/order?action=panel&error=" + URLEncoder.encode("Error al actualizar progreso: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private Order findOrderOrError(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        Order order = dao.findById(id);
        if (order == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Orden no encontrada");
            throw new IOException("Orden no encontrada: " + id);
        }
        return order;
    }

    public static class AssignmentPreview {
        private final int orderItemId;
        private final OrderItem orderItem;
        private final LocalDate slotDate;
        private final double assignedHours;

        public AssignmentPreview(int orderItemId, OrderItem orderItem, LocalDate slotDate, double assignedHours) {
            this.orderItemId = orderItemId;
            this.orderItem = orderItem;
            this.slotDate = slotDate;
            this.assignedHours = assignedHours;
        }

        public int getOrderItemId() { return orderItemId; }
        public OrderItem getOrderItem() { return orderItem; }
        public LocalDate getSlotDate() { return slotDate; }
        public double getAssignedHours() { return assignedHours; }
    }
}
