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

import xyz.lorcasdev.model.Item;
import xyz.lorcasdev.model.dao.ItemDAO;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/item")
public class ItemServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ItemDAO dao = new ItemDAO();
    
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
            List<Item> items = dao.findAll();
            req.setAttribute("items", items);
            ServletHelper.forward(req, resp, "item/list");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
            ServletHelper.forward(req, resp, "item/list");
        }
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Item item = findItemOrError(req, resp);
            req.setAttribute("item", item);
            ServletHelper.forward(req, resp, "item/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/item?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletHelper.forward(req, resp, "item/form");
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Item item = findItemOrError(req, resp);
            req.setAttribute("item", item);
            ServletHelper.forward(req, resp, "item/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/item?action=list&error=" + URLEncoder.encode("Error de BD al cargar edición: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Item item = new Item();
            item.setName(req.getParameter("name"));
            item.setDescription(req.getParameter("description"));
            item.setBaseUnitPrice(ServletHelper.parseIntParam(req, "baseUnitPrice"));
            item.setBaseEstimatedHours(ServletHelper.parseDoubleParam(req, "baseEstimatedHours"));
            item.setActive("on".equals(req.getParameter("isActive")));

            dao.save(item);
            resp.sendRedirect(req.getContextPath() + "/item?action=list&msg=" + URLEncoder.encode("Item creado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "item/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al guardar: " + e.getMessage());
            ServletHelper.forward(req, resp, "item/form");
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Item item = findItemOrError(req, resp);
            item.setName(req.getParameter("name"));
            item.setDescription(req.getParameter("description"));
            item.setBaseUnitPrice(ServletHelper.parseIntParam(req, "baseUnitPrice"));
            item.setBaseEstimatedHours(ServletHelper.parseDoubleParam(req, "baseEstimatedHours"));
            item.setActive("on".equals(req.getParameter("isActive")));

            dao.update(item);
            resp.sendRedirect(req.getContextPath() + "/item?action=list&msg=" + URLEncoder.encode("Item actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "item/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al actualizar: " + e.getMessage());
            ServletHelper.forward(req, resp, "item/form");
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Item item = findItemOrError(req, resp);
            dao.delete(item.getId());
            resp.sendRedirect(req.getContextPath() + "/item?action=list&msg=" + URLEncoder.encode("Item eliminado exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/item?action=list&error=" + URLEncoder.encode("Error al eliminar el item: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }
    
    private Item findItemOrError(HttpServletRequest req, HttpServletResponse resp) 
            throws IOException, SQLException {
        int id = ServletHelper.parseIntParam(req, "id");
        Item item = dao.findById(id);
        if (item == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item no encontrado");
            throw new IOException("Item no encontrado: " + id);
        }
        return item;
    }
}
