package xyz.lorcasdev.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import xyz.lorcasdev.model.CartItem;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.Customer;
import xyz.lorcasdev.model.Order;
import xyz.lorcasdev.model.Quote;
import xyz.lorcasdev.model.QuoteItem;
import xyz.lorcasdev.model.dao.CatalogDAO;
import xyz.lorcasdev.model.dao.CatalogItemDAO;
import xyz.lorcasdev.model.dao.CustomerDAO;
import xyz.lorcasdev.model.dao.OrderDAO;
import xyz.lorcasdev.model.dao.OrderItemDAO;
import xyz.lorcasdev.model.dao.PaymentDAO;
import xyz.lorcasdev.model.dao.QuoteDAO;
import xyz.lorcasdev.model.dao.QuoteItemDAO;
import xyz.lorcasdev.model.enums.DiscountType;
import xyz.lorcasdev.model.enums.OrderStatus;
import xyz.lorcasdev.model.enums.QuoteStatus;
import xyz.lorcasdev.util.DatabaseConfig;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/quote")
public class QuoteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String CART_SESSION_KEY = "cart";

    private final QuoteDAO dao = new QuoteDAO();
    private final QuoteItemDAO quoteItemDAO = new QuoteItemDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final CatalogDAO catalogDAO = new CatalogDAO();
    private final CatalogItemDAO catalogItemDAO = new CatalogItemDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "list"      -> list(req, resp);
            case "detail"    -> detail(req, resp);
            case "new"       -> showCatalogSelection(req, resp);
            case "items"     -> showItems(req, resp);
            case "edit"      -> showEdit(req, resp);
            case "send"      -> send(req, resp);
            case "approve"   -> approve(req, resp);
            case "reject"    -> reject(req, resp);
            case "discount"  -> showDiscountForm(req, resp);
            case "clearcart" -> clearCart(req, resp);
            case "removeCatalogFromCart" -> removeCatalogFromCart(req, resp);
            case "removeCatalog" -> removeCatalog(req, resp);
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

        switch (action) {
            case "preview"    -> preview(req, resp);
            case "addcart"    -> addToCart(req, resp);
            case "create"     -> createQuote(req, resp);
            case "addItems"   -> addOptionalItems(req, resp);
            case "setdiscount" -> setDiscount(req, resp);
            default           -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            dao.expireStaleDrafts();

            String role = (String) req.getSession().getAttribute("role");
            List<Quote> quotes;
            if ("COMERCIAL".equals(role)) {
                int userId = (int) req.getSession().getAttribute("userId");
                quotes = dao.findByUserId(userId);
            } else {
                quotes = dao.findAll();
            }
            req.setAttribute("quotes", quotes);
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
        }
        ServletHelper.forward(req, resp, "quote/list");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Quote quote = findQuoteOrError(req, resp);
            req.setAttribute("quote", quote);
            req.setAttribute("quoteItems", quoteItemDAO.findByQuoteId(quote.getId()));
            ServletHelper.forward(req, resp, "quote/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    @SuppressWarnings("unchecked")
    private void showCatalogSelection(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden crear cotizaciones");
            return;
        }
        try {
            List<Integer> selectedCatalogIds = new ArrayList<>();

            String quoteIdParam = req.getParameter("quoteId");
            if (quoteIdParam != null && !quoteIdParam.isEmpty()) {
                Quote quote = dao.findById(Integer.parseInt(quoteIdParam));
                if (quote != null && quote.getStatus() == QuoteStatus.DRAFT) {
                    req.setAttribute("quote", quote);
                    List<QuoteItem> quoteItems = quoteItemDAO.findByQuoteId(quote.getId());
                    for (QuoteItem qi : quoteItems) {
                        int catId = qi.getCatalogItem().getCatalog().getId();
                        if (!selectedCatalogIds.contains(catId)) {
                            selectedCatalogIds.add(catId);
                        }
                    }
                }
            } else {
                HttpSession session = req.getSession();
                List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
                if (cart != null) {
                    for (CartItem ci : cart) {
                        CatalogItem catalogItem = catalogItemDAO.findById(ci.getCatalogItemId());
                        if (catalogItem != null) {
                            int catId = catalogItem.getCatalog().getId();
                            if (!selectedCatalogIds.contains(catId)) {
                                selectedCatalogIds.add(catId);
                            }
                        }
                    }
                }
            }

            req.setAttribute("selectedCatalogIds", selectedCatalogIds);
            req.setAttribute("catalogs", catalogDAO.findAll());
        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar catálogos: " + e.getMessage());
        }
        ServletHelper.forward(req, resp, "quote/catalog-select");
    }

    private void showItems(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden crear cotizaciones");
            return;
        }

        HttpSession session = req.getSession();
        List<CartItem> cart = getCart(session);

        int subtotal = 0;
        double hours = 0;
        for (CartItem ci : cart) {
            subtotal += ci.getLineTotal();
            hours += ci.getLineHours();
        }
        req.setAttribute("cartItems", cart);
        req.setAttribute("cartSubtotal", subtotal);
        req.setAttribute("cartHours", hours);

        List<CatalogItem> optionalItems = new ArrayList<>();
        try {
            List<Integer> catalogIdsInCart = new ArrayList<>();
            for (CartItem ci : cart) {
                int catId = ci.getCatalogId();
                if (catId > 0 && !catalogIdsInCart.contains(catId)) {
                    catalogIdsInCart.add(catId);
                }
            }
            for (int catId : catalogIdsInCart) {
                List<CatalogItem> allItems = catalogItemDAO.findByCatalogId(catId);
                for (CatalogItem ci : allItems) {
                    if (ci.isOptional() && ci.isActive()) {
                        boolean alreadyInCart = false;
                        for (CartItem cartItem : cart) {
                            if (cartItem.getCatalogItemId() == ci.getId()) {
                                alreadyInCart = true;
                                break;
                            }
                        }
                        if (!alreadyInCart) {
                            optionalItems.add(ci);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar ítems opcionales: " + e.getMessage());
        }
        req.setAttribute("optionalItems", optionalItems);
        ServletHelper.forward(req, resp, "quote/items");
    }

    @SuppressWarnings("unchecked")
    private void preview(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden crear cotizaciones");
            return;
        }
        try {
            String[] selectedCatalogs = req.getParameterValues("selectedCatalogs");
            if (selectedCatalogs == null || selectedCatalogs.length == 0) {
                String errorTarget = req.getParameter("quoteId") != null
                    ? "editCatalogs&id=" + req.getParameter("quoteId")
                    : "new";
                resp.sendRedirect(req.getContextPath() + "/quote?action=" + errorTarget + "&error=" + URLEncoder.encode("Seleccione al menos un servicio", StandardCharsets.UTF_8));
                return;
            }

            String quoteIdParam = req.getParameter("quoteId");
            if (quoteIdParam != null && !quoteIdParam.isEmpty()) {
                int quoteId = Integer.parseInt(quoteIdParam);
                Quote quote = dao.findById(quoteId);
                if (quote == null || quote.getStatus() != QuoteStatus.DRAFT) {
                    resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Cotización no encontrada o no está en borrador", StandardCharsets.UTF_8));
                    return;
                }

                List<QuoteItem> existingItems = quoteItemDAO.findByQuoteId(quoteId);
                List<Integer> existingCatalogItemIds = new ArrayList<>();
                for (QuoteItem qi : existingItems) {
                    existingCatalogItemIds.add(qi.getCatalogItem().getId());
                }

                int additionalSubtotal = 0;
                double additionalHours = 0;

                for (String catIdStr : selectedCatalogs) {
                    int catalogId = Integer.parseInt(catIdStr);
                    List<CatalogItem> items = catalogItemDAO.findByCatalogId(catalogId);
                    for (CatalogItem ci : items) {
                        if (ci.isActive() && !ci.isOptional() && !existingCatalogItemIds.contains(ci.getId())) {
                            int price = ci.getFinalPrice();
                            double hours = ci.getFinalEstimatedHours();
                            additionalSubtotal += price;
                            additionalHours += hours;

                            QuoteItem qi = new QuoteItem();
                            qi.setCatalogItem(ci);
                            qi.setQuantity(1);
                            qi.setUnitPrice(price);
                            qi.setLineTotal(price);
                            qi.setEstimatedHours(hours);
                            quoteItemDAO.save(qi, quoteId);
                        }
                    }
                }

                quote.setSubtotal(quote.getSubtotal() + additionalSubtotal);
                quote.setTotal(quote.getSubtotal() - quote.getDiscountAmount());
                quote.setEstimatedHours(quote.getEstimatedHours() + additionalHours);
                dao.update(quote);

                resp.sendRedirect(req.getContextPath() + "/quote?action=edit&id=" + quoteId + "&msg=" + URLEncoder.encode("Catálogos agregados exitosamente", StandardCharsets.UTF_8));
            } else {
                HttpSession session = req.getSession();
                List<CartItem> cart = getCart(session);

                for (String catIdStr : selectedCatalogs) {
                    int catalogId = Integer.parseInt(catIdStr);
                    List<CatalogItem> items = catalogItemDAO.findByCatalogId(catalogId);
                    for (CatalogItem ci : items) {
                        if (ci.isActive() && !ci.isOptional()) {
                            boolean alreadyInCart = false;
                            for (CartItem existing : cart) {
                                if (existing.getCatalogItemId() == ci.getId()) {
                                    alreadyInCart = true;
                                    break;
                                }
                            }
                            if (!alreadyInCart) {
                                cart.add(new CartItem(ci));
                            }
                        }
                    }
                }

                resp.sendRedirect(req.getContextPath() + "/quote?action=items");
            }
        } catch (Exception e) {
            req.setAttribute("error", "Error al procesar selección: " + e.getMessage());
            try {
                req.setAttribute("catalogs", catalogDAO.findAll());
            } catch (SQLException ignored) {}
            ServletHelper.forward(req, resp, "quote/catalog-select");
        }
    }

    @SuppressWarnings("unchecked")
    private void addToCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden modificar cotizaciones");
            return;
        }
        try {
            String[] selectedItems = req.getParameterValues("selectedOptionalItems");
            HttpSession session = req.getSession();
            List<CartItem> cart = getCart(session);

            if (selectedItems != null && selectedItems.length > 0) {
                for (String itemIdStr : selectedItems) {
                    int catalogItemId = Integer.parseInt(itemIdStr);
                    CatalogItem ci = catalogItemDAO.findById(catalogItemId);
                    if (ci != null) {
                        cart.add(new CartItem(ci));
                    }
                }
            }

            resp.sendRedirect(req.getContextPath() + "/quote?action=items");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=items&error=" + URLEncoder.encode("Error: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    @SuppressWarnings("unchecked")
    private void clearCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden modificar cotizaciones");
            return;
        }
        req.getSession().removeAttribute(CART_SESSION_KEY);
        resp.sendRedirect(req.getContextPath() + "/quote?action=items");
    }

    @SuppressWarnings("unchecked")
    private void removeCatalogFromCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden modificar cotizaciones");
            return;
        }
        String catalogName = req.getParameter("catalogName");
        if (catalogName != null && !catalogName.isEmpty()) {
            HttpSession session = req.getSession();
            List<CartItem> cart = getCart(session);
            cart.removeIf(ci -> catalogName.equals(ci.getCatalogName()));
        }
        resp.sendRedirect(req.getContextPath() + "/quote?action=items");
    }

    private void removeCatalog(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden modificar cotizaciones");
            return;
        }
        try {
            Quote quote = findQuoteOrError(req, resp);
            if (quote.getStatus() != QuoteStatus.DRAFT) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&error=" + URLEncoder.encode("Solo se pueden editar cotizaciones en borrador", StandardCharsets.UTF_8));
                return;
            }
            int catalogId = ServletHelper.parseIntParam(req, "catalogId");
            quoteItemDAO.deleteByQuoteAndCatalog(quote.getId(), catalogId);

            List<QuoteItem> remaining = quoteItemDAO.findByQuoteId(quote.getId());
            int subtotal = 0;
            double hours = 0;
            for (QuoteItem qi : remaining) {
                subtotal += qi.getLineTotal();
                hours += qi.getEstimatedHours();
            }
            quote.setSubtotal(subtotal);
            quote.setTotal(subtotal - quote.getDiscountAmount());
            quote.setEstimatedHours(hours);
            dao.update(quote);

            resp.sendRedirect(req.getContextPath() + "/quote?action=edit&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Catálogo removido de la cotización", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al eliminar catálogo: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    @SuppressWarnings("unchecked")
    private void createQuote(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden crear cotizaciones");
            return;
        }
        try {
            HttpSession session = req.getSession();
            List<CartItem> cart = getCart(session);

            if (cart.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=items&error=" + URLEncoder.encode("El carrito está vacío", StandardCharsets.UTF_8));
                return;
            }

            String[] selectedOptionalIds = req.getParameterValues("selectedOptionalItems");
            List<CartItem> optionalToAdd = new ArrayList<>();
            if (selectedOptionalIds != null) {
                for (String idStr : selectedOptionalIds) {
                    int catalogItemId = Integer.parseInt(idStr);
                    CatalogItem ci = catalogItemDAO.findById(catalogItemId);
                    if (ci != null) {
                        optionalToAdd.add(new CartItem(ci));
                    }
                }
            }

            Integer userId = (Integer) session.getAttribute("userId");
            if (userId == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            Customer myCustomer = customerDAO.findByUserId(userId);
            if (myCustomer == null) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=items&error=" + URLEncoder.encode("Debe crear un perfil de cliente antes de generar cotizaciones", StandardCharsets.UTF_8));
                return;
            }

            Quote quote = new Quote();
            quote.setUserId(userId);
            quote.setCustomer(myCustomer);
            quote.setStatus(QuoteStatus.DRAFT);
            quote.setDiscountType(DiscountType.NONE);
            quote.setDiscountValue(0);
            quote.setDiscountAmount(0);
            quote.setValidUntil(LocalDateTime.now().plusDays(30));

            int subtotal = 0;
            double estimatedHours = 0;
            for (CartItem ci : cart) {
                subtotal += ci.getLineTotal();
                estimatedHours += ci.getLineHours();
            }
            for (CartItem ci : optionalToAdd) {
                subtotal += ci.getLineTotal();
                estimatedHours += ci.getLineHours();
            }
            quote.setSubtotal(subtotal);
            quote.setTotal(subtotal);
            quote.setEstimatedHours(estimatedHours);

            int quoteId;
            try (Connection con = DatabaseConfig.getInstance().getConexion()) {
                con.setAutoCommit(false);
                try {
                    quoteId = dao.save(con, quote);

                    for (CartItem ci : cart) {
                        CatalogItem catalogItem = catalogItemDAO.findById(ci.getCatalogItemId());
                        QuoteItem qi = new QuoteItem();
                        qi.setCatalogItem(catalogItem);
                        qi.setQuantity(ci.getQuantity());
                        qi.setUnitPrice(ci.getPrice());
                        qi.setLineTotal(ci.getLineTotal());
                        qi.setEstimatedHours(ci.getHours());
                        quoteItemDAO.save(con, qi, quoteId);
                    }
                    for (CartItem ci : optionalToAdd) {
                        CatalogItem catalogItem = catalogItemDAO.findById(ci.getCatalogItemId());
                        QuoteItem qi = new QuoteItem();
                        qi.setCatalogItem(catalogItem);
                        qi.setQuantity(ci.getQuantity());
                        qi.setUnitPrice(ci.getPrice());
                        qi.setLineTotal(ci.getLineTotal());
                        qi.setEstimatedHours(ci.getHours());
                        quoteItemDAO.save(con, qi, quoteId);
                    }

                    con.commit();
                } catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            }

            session.removeAttribute(CART_SESSION_KEY);

            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quoteId + "&msg=" + URLEncoder.encode("Cotización creada exitosamente", StandardCharsets.UTF_8));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=items&error=" + URLEncoder.encode("Error al crear cotización: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showOptionalItems(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden crear cotizaciones");
            return;
        }
        try {
            Quote quote = findQuoteOrError(req, resp);
            if (quote.getStatus() != QuoteStatus.DRAFT) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Solo se pueden editar cotizaciones en borrador", StandardCharsets.UTF_8));
                return;
            }

            List<QuoteItem> quoteItems = quoteItemDAO.findByQuoteId(quote.getId());
            List<QuoteItem> requiredItems = new ArrayList<>();
            List<CatalogItem> optionalItems = new ArrayList<>();

            for (QuoteItem qi : quoteItems) {
                if (!qi.getCatalogItem().isOptional()) {
                    requiredItems.add(qi);
                }
            }

            List<Integer> catalogIds = new ArrayList<>();
            for (QuoteItem qi : quoteItems) {
                int catId = qi.getCatalogItem().getCatalog().getId();
                if (!catalogIds.contains(catId)) {
                    catalogIds.add(catId);
                }
            }

            for (int catId : catalogIds) {
                List<CatalogItem> allItems = catalogItemDAO.findByCatalogId(catId);
                for (CatalogItem ci : allItems) {
                    if (ci.isOptional() && ci.isActive()) {
                        boolean alreadyAdded = false;
                        for (QuoteItem qi : quoteItems) {
                            if (qi.getCatalogItem().getId() == ci.getId()) {
                                alreadyAdded = true;
                                break;
                            }
                        }
                        if (!alreadyAdded) {
                            optionalItems.add(ci);
                        }
                    }
                }
            }

            req.setAttribute("quote", quote);
            req.setAttribute("requiredItems", requiredItems);
            req.setAttribute("optionalItems", optionalItems);
        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar ítems: " + e.getMessage());
        }
        ServletHelper.forward(req, resp, "quote/items");
    }

    private void addOptionalItems(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden modificar cotizaciones");
            return;
        }
        try {
            Quote quote = findQuoteOrError(req, resp);

            String[] selectedItems = req.getParameterValues("selectedOptionalItems");

            if (selectedItems != null && selectedItems.length > 0) {
                int additionalSubtotal = 0;
                double additionalHours = 0;

                for (String itemIdStr : selectedItems) {
                    int catalogItemId = Integer.parseInt(itemIdStr);
                    CatalogItem ci = catalogItemDAO.findById(catalogItemId);
                    if (ci != null) {
                        int price = ci.getFinalPrice();
                        double hours = ci.getFinalEstimatedHours();
                        additionalSubtotal += price;
                        additionalHours += hours;

                        QuoteItem qi = new QuoteItem();
                        qi.setCatalogItem(ci);
                        qi.setQuantity(1);
                        qi.setUnitPrice(price);
                        qi.setLineTotal(price);
                        qi.setEstimatedHours(hours);
                        quoteItemDAO.save(qi, quote.getId());
                    }
                }

                quote.setSubtotal(quote.getSubtotal() + additionalSubtotal);
                quote.setTotal(quote.getTotal() + additionalSubtotal);
                quote.setEstimatedHours(quote.getEstimatedHours() + additionalHours);
                dao.update(quote);
            }

            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Cotización actualizada", StandardCharsets.UTF_8));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if ("ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Los administradores no pueden editar cotizaciones");
            return;
        }
        showOptionalItems(req, resp);
    }

    private void send(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Quote quote = findQuoteOrError(req, resp);
            if (quote.getStatus() != QuoteStatus.DRAFT) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Solo se pueden enviar cotizaciones en borrador", StandardCharsets.UTF_8));
                return;
            }
            dao.updateStatus(quote.getId(), QuoteStatus.SENT);
            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Cotización enviada para revisión", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al enviar cotización: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void approve(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Quote quote = findQuoteOrError(req, resp);
            if (quote.getStatus() != QuoteStatus.SENT) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Solo se pueden aprobar cotizaciones enviadas", StandardCharsets.UTF_8));
                return;
            }

            int orderId;
            try (Connection con = DatabaseConfig.getInstance().getConexion()) {
                con.setAutoCommit(false);
                try {
                    dao.updateStatus(con, quote.getId(), QuoteStatus.APPROVED);

                    Order order = new Order();
                    order.setCustomer(quote.getCustomer());
                    order.setQuote(quote);
                    order.setUserId(quote.getUserId());
                    order.setStatus(OrderStatus.PENDING);
                    order.setSubtotal(quote.getSubtotal());
                    order.setDiscountAmount(quote.getDiscountAmount());
                    order.setTotal(quote.getTotal());
                    orderId = orderDAO.save(con, order);

                    List<QuoteItem> quoteItems = quoteItemDAO.findByQuoteId(quote.getId());
                    for (QuoteItem qi : quoteItems) {
                        xyz.lorcasdev.model.OrderItem oi = new xyz.lorcasdev.model.OrderItem();
                        oi.setOrder(new xyz.lorcasdev.model.Order(orderId));
                        oi.setCatalogItem(qi.getCatalogItem());
                        oi.setQuantity(qi.getQuantity());
                        oi.setUnitPrice(qi.getUnitPrice());
                        oi.setLineTotal(qi.getLineTotal());
                        oi.setEstimatedHours(qi.getEstimatedHours());
                        orderItemDAO.save(con, oi);
                    }

                    con.commit();
                } catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            }

            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Cotización aprobada. Orden #" + orderId + " creada. El cliente debe realizar el pago inicial.", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al aprobar cotización: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void reject(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Quote quote = findQuoteOrError(req, resp);
            if (quote.getStatus() != QuoteStatus.SENT) {
                resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Solo se pueden rechazar cotizaciones enviadas", StandardCharsets.UTF_8));
                return;
            }
            dao.updateStatus(quote.getId(), QuoteStatus.REJECTED);
            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Cotización rechazada", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al rechazar cotización: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showDiscountForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if (!"ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo administradores pueden gestionar descuentos");
            return;
        }
        try {
            Quote quote = findQuoteOrError(req, resp);
            req.setAttribute("quote", quote);
            ServletHelper.forward(req, resp, "quote/discount");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al cargar cotización: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void setDiscount(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = (String) req.getSession().getAttribute("role");
        if (!"ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo administradores pueden gestionar descuentos");
            return;
        }
        try {
            Quote quote = findQuoteOrError(req, resp);
            DiscountType discountType = DiscountType.fromDb(req.getParameter("discountType"));
            int discountValue = ServletHelper.parseIntParam(req, "discountValue");

            int discountAmount = 0;
            switch (discountType) {
                case PERCENTAGE -> discountAmount = (int) Math.round(quote.getSubtotal() * discountValue / 100.0);
                case FIXED -> discountAmount = discountValue;
                case NONE -> { discountValue = 0; discountAmount = 0; }
            }

            if (discountAmount > quote.getSubtotal()) {
                req.setAttribute("error", "El descuento no puede exceder el subtotal ($" + quote.getSubtotal() + ")");
                try {
                    Quote q = dao.findById(ServletHelper.parseIntParam(req, "id"));
                    req.setAttribute("quote", q);
                } catch (SQLException ignored) {}
                ServletHelper.forward(req, resp, "quote/discount");
                return;
            }

            quote.setDiscountType(discountType);
            quote.setDiscountValue(discountValue);
            quote.setDiscountAmount(discountAmount);
            quote.setTotal(quote.getSubtotal() - discountAmount);
            dao.update(quote);
            resp.sendRedirect(req.getContextPath() + "/quote?action=detail&id=" + quote.getId() + "&msg=" + URLEncoder.encode("Descuento actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try {
                Quote q = dao.findById(ServletHelper.parseIntParam(req, "id"));
                req.setAttribute("quote", q);
            } catch (SQLException ignored) {}
            ServletHelper.forward(req, resp, "quote/discount");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/quote?action=list&error=" + URLEncoder.encode("Error al actualizar descuento: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private Quote findQuoteOrError(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        Quote quote = dao.findById(id);
        if (quote == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Cotización no encontrada");
            throw new IOException("Cotización no encontrada: " + id);
        }
        return quote;
    }
}
