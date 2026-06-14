package xyz.lorcasdev.controller;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import xyz.lorcasdev.model.Catalog;
import xyz.lorcasdev.model.CatalogItem;
import xyz.lorcasdev.model.dao.CatalogDAO;
import xyz.lorcasdev.model.dao.CatalogItemDAO;
import xyz.lorcasdev.util.ServletHelper;

@WebServlet("/catalog")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class CatalogServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private final CatalogDAO dao = new CatalogDAO();
    private final CatalogItemDAO catalogItemDAO = new CatalogItemDAO();
    
    // ── GET ───────────────────────────────────────────────────────────────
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

    // ── POST ──────────────────────────────────────────────────────────────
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

    // ── Listar ────────────────────────────────────────────────────────────
    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Catalog> catalogs = dao.findAll();
            req.setAttribute("catalogs", catalogs);
            ServletHelper.forward(req, resp, "catalog/list");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al listar: " + e.getMessage());
            ServletHelper.forward(req, resp, "catalog/list");
        }
    }

    // ── Detalle ───────────────────────────────────────────────────────────
    private void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
    	    Catalog catalog = findCatalogOrError(req, resp);
    	    List<CatalogItem> catalogItems = catalogItemDAO.findByCatalogId(catalog.getId());
    	    req.setAttribute("catalog", catalog);
    	    req.setAttribute("catalogItems", catalogItems);
    	    ServletHelper.forward(req, resp, "catalog/detail");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&error=" + URLEncoder.encode("Error de BD al obtener detalle: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    // ── Mostrar formulario nuevo ──────────────────────────────────────────
    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
    	ServletHelper.forward(req, resp, "catalog/form");
    }

    // ── Mostrar formulario edición ────────────────────────────────────────
    private void showEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Catalog catalog = findCatalogOrError(req, resp);
            req.setAttribute("catalog", catalog);
            ServletHelper.forward(req, resp, "catalog/form");
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&error=" + URLEncoder.encode("Error de BD al cargar edición: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    // ── Guardar nuevo ─────────────────────────────────────────────────────
    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String name        = req.getParameter("name");
            String description = req.getParameter("description");
            
            Catalog catalog = new Catalog(name, description);
            
            String imageUrl = processImageUpload(req);
            if (imageUrl != null) {
                catalog.setImageUrl(imageUrl);
            }

            dao.save(catalog);
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&msg=" + URLEncoder.encode("Catálogo creado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "catalog/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al guardar: " + e.getMessage());
            ServletHelper.forward(req, resp, "catalog/form");
        }
    }

    // ── Actualizar ────────────────────────────────────────────────────────
    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Catalog catalog = findCatalogOrError(req, resp);
        	
            catalog.setName(req.getParameter("name"));
            catalog.setDescription(req.getParameter("description"));

            String imageUrl = processImageUpload(req);
            if (imageUrl != null) {
                catalog.setImageUrl(imageUrl);
            }

            dao.update(catalog);
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&msg=" + URLEncoder.encode("Catálogo actualizado exitosamente", StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            ServletHelper.forward(req, resp, "catalog/form");
        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos al actualizar: " + e.getMessage());
            ServletHelper.forward(req, resp, "catalog/form");
        }
    }

    // ── Eliminar ──────────────────────────────────────────────────────────
    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
        	Catalog catalog = findCatalogOrError(req, resp);
            
        	dao.delete(catalog.getId());
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&msg=" + URLEncoder.encode("Catálogo eliminado exitosamente", StandardCharsets.UTF_8));
        } catch (SQLException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?action=list&error=" + URLEncoder.encode("Error al eliminar el catálogo: " + e.getMessage(), StandardCharsets.UTF_8));
        }
    }
    
    private Catalog findCatalogOrError(HttpServletRequest req, HttpServletResponse resp) 
    		throws IOException, SQLException {
    	int id = ServletHelper.parseIntParam(req, "id");
        Catalog catalog = dao.findById(id);
        if (catalog == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Catálogo no encontrado");
            throw new IOException("Catálogo no encontrado: " + id);
        }
        
        return catalog;
    }

    // ── Subida de imágenes ────────────────────────────────────────────────
    private String processImageUpload(HttpServletRequest req)
	        throws IOException, ServletException {

	    Part filePart = req.getPart("image");

	    if (filePart != null && filePart.getSize() > 0) {

	        String fileName = Paths.get(filePart.getSubmittedFileName())
	                .getFileName()
	                .toString();

	        String uploadPath = getServletContext().getRealPath("/uploads");

	        File uploadDir = new File(uploadPath);
	        if (!uploadDir.exists()) {
	            uploadDir.mkdirs();
	        }

	        String uniqueFileName =
	                System.currentTimeMillis() + "_" + fileName;

	        filePart.write(
	                uploadPath + File.separator + uniqueFileName
	        );

	        return "uploads/" + uniqueFileName;
	    }

	    return null;
	}
}