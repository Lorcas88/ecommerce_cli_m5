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

import xyz.lorcasdev.model.Catalog;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.Item;
import xyz.lorcasdev.model.dao.CatalogDAO;
import xyz.lorcasdev.model.dao.CatalogItemDAO;
import xyz.lorcasdev.model.dao.ItemDAO;
import xyz.lorcasdev.model.enums.ComplexityLevel;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/catalog-item")
public class CatalogItemServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CatalogItemDAO dao = new CatalogItemDAO();
    private final CatalogDAO catalogDAO = new CatalogDAO();
    private final ItemDAO itemDAO = new ItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "new";

        switch (action) {
            case "new"  -> showForm(req, resp);
            case "edit" -> showEdit(req, resp);
            default     -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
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

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String catalogIdParam = req.getParameter("catalogId");
        boolean fromCatalog = "1".equals(req.getParameter("fromCatalog"));
        int catalogId = (catalogIdParam != null && !catalogIdParam.isEmpty()) ? Integer.parseInt(catalogIdParam) : 0;

        loadCatalogsAndItems(req, fromCatalog ? catalogId : 0);
        if (catalogId > 0) {
            req.setAttribute("prefillCatalogId", catalogId);
        }
        if (fromCatalog) {
            req.setAttribute("fromCatalog", true);
        }
        ServletHelper.forward(req, resp, "catalog-item/form");
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            CatalogItem catalogItem = findCatalogItemOrError(req, resp);
            req.setAttribute("catalogItem", catalogItem);
            boolean fromCatalog = "1".equals(req.getParameter("fromCatalog"));
            loadCatalogsAndItems(req, fromCatalog ? catalogItem.getCatalog().getId() : 0);
            if (fromCatalog) {
                req.setAttribute("fromCatalog", true);
                req.setAttribute("prefillCatalogId", catalogItem.getCatalog().getId());
            }
            ServletHelper.forward(req, resp, "catalog-item/form");
        } catch (SQLException e) {
            int catalogId = ServletHelper.parseIntParam(req, "catalogId");
            resp.sendRedirect(req.getContextPath() + "/catalog?action=detail&id=" + catalogId + "&error=" + URLEncoder.encode("Error de BD al cargar edición: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int catalogId = ServletHelper.parseIntParam(req, "catalogId");
        try {
            CatalogItem catalogItem = new CatalogItem();
            catalogItem.setCatalog(new Catalog(catalogId));
            catalogItem.setItem(new Item(ServletHelper.parseIntParam(req, "itemId")));
            catalogItem.setIsOptional("on".equals(req.getParameter("isOptional")));
            catalogItem.setActive("on".equals(req.getParameter("isActive")));
            catalogItem.setComplexityLevel(ComplexityLevel.fromDb(req.getParameter("complexityLevel")));
            String priceOverrideStr = req.getParameter("priceOverride");
            if (priceOverrideStr != null && !priceOverrideStr.isEmpty()) {
                catalogItem.setPriceOverride(ServletHelper.parseIntParam(req, "priceOverride"));
            }
            String hoursOverrideStr = req.getParameter("hoursOverride");
            if (hoursOverrideStr != null && !hoursOverrideStr.isEmpty()) {
                catalogItem.setHoursOverride(ServletHelper.parseDoubleParam(req, "hoursOverride"));
            }

            dao.save(catalogItem);
            catalogDAO.recalculateTotals(catalogItem.getCatalog().getId());

            resp.sendRedirect(req.getContextPath() + "/catalog?action=detail&id=" + catalogItem.getCatalog().getId() + "&msg=" + URLEncoder.encode("Servicio agregado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            loadCatalogsAndItems(req, catalogId);
            if (catalogId > 0) {
                req.setAttribute("prefillCatalogId", catalogId);
                req.setAttribute("fromCatalog", true);
            }
            ServletHelper.forward(req, resp, "catalog-item/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al guardar: " + e.getMessage());
            loadCatalogsAndItems(req, catalogId);
            if (catalogId > 0) {
                req.setAttribute("prefillCatalogId", catalogId);
                req.setAttribute("fromCatalog", true);
            }
            ServletHelper.forward(req, resp, "catalog-item/form");
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int catalogId = ServletHelper.parseIntParam(req, "catalogId");
        try {
            CatalogItem catalogItem = findCatalogItemOrError(req, resp);
            catalogItem.setCatalog(new Catalog(catalogId));
            catalogItem.setItem(new Item(ServletHelper.parseIntParam(req, "itemId")));
            catalogItem.setIsOptional("on".equals(req.getParameter("isOptional")));
            catalogItem.setActive("on".equals(req.getParameter("isActive")));
            catalogItem.setComplexityLevel(ComplexityLevel.fromDb(req.getParameter("complexityLevel")));
            String priceOverrideStr = req.getParameter("priceOverride");
            if (priceOverrideStr != null && !priceOverrideStr.isEmpty()) {
                catalogItem.setPriceOverride(ServletHelper.parseIntParam(req, "priceOverride"));
            } else {
                catalogItem.setPriceOverride(null);
            }
            String hoursOverrideStr = req.getParameter("hoursOverride");
            if (hoursOverrideStr != null && !hoursOverrideStr.isEmpty()) {
                catalogItem.setHoursOverride(ServletHelper.parseDoubleParam(req, "hoursOverride"));
            } else {
                catalogItem.setHoursOverride(null);
            }

            dao.update(catalogItem);
            catalogDAO.recalculateTotals(catalogItem.getCatalog().getId());

            resp.sendRedirect(req.getContextPath() + "/catalog?action=detail&id=" + catalogItem.getCatalog().getId() + "&msg=" + URLEncoder.encode("Servicio actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            loadCatalogsAndItems(req, catalogId);
            if (catalogId > 0) {
                req.setAttribute("prefillCatalogId", catalogId);
                req.setAttribute("fromCatalog", true);
            }
            ServletHelper.forward(req, resp, "catalog-item/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al actualizar: " + e.getMessage());
            loadCatalogsAndItems(req, catalogId);
            if (catalogId > 0) {
                req.setAttribute("prefillCatalogId", catalogId);
                req.setAttribute("fromCatalog", true);
            }
            ServletHelper.forward(req, resp, "catalog-item/form");
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int catalogId = 0;
        try {
            CatalogItem catalogItem = findCatalogItemOrError(req, resp);
            catalogId = catalogItem.getCatalog().getId();
            dao.delete(catalogItem.getId());
            catalogDAO.recalculateTotals(catalogId);

            resp.sendRedirect(req.getContextPath() + "/catalog?action=detail&id=" + catalogId + "&msg=" + URLEncoder.encode("Servicio eliminado exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            String errorMsg;
            if (e.getMessage() != null && e.getMessage().contains("fk_quote_item_catalog_item")) {
                errorMsg = "No se puede eliminar: este servicio está siendo usado en una cotización existente. Para eliminarlo, primero debe desactivarlo.";
            } else {
                errorMsg = "Error al eliminar relación: " + e.getMessage();
            }
            resp.sendRedirect(req.getContextPath() + "/catalog?action=detail&id=" + catalogId + "&error=" + URLEncoder.encode(errorMsg, StandardCharsets.UTF_8));
        }
    }

    private CatalogItem findCatalogItemOrError(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        CatalogItem catalogItem = dao.findById(id);
        if (catalogItem == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Relación no encontrada");
            throw new IOException("CatalogItem no encontrado: " + id);
        }
        return catalogItem;
    }

    private void loadCatalogsAndItems(HttpServletRequest req, int catalogId) {
        try {
            req.setAttribute("catalogs", catalogDAO.findAll());
        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar catálogos: " + e.getMessage());
        }
        try {
            List<Item> items;
            CatalogItem current = (CatalogItem) req.getAttribute("catalogItem");
            if (current != null) {
                items = itemDAO.findAll();
            } else if (catalogId > 0) {
                items = itemDAO.findAvailableByCatalogId(catalogId);
            } else {
                items = itemDAO.findAll();
            }
            req.setAttribute("items", items);
        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar ítems: " + e.getMessage());
        }
    }
}
