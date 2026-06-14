package xyz.lorcasdev.util;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ServletHelper {
	// Parse a numeric string param into Integer, throwing an IllegalArgumentException if invalid
    public static int parseIntParam(HttpServletRequest req, String param) {
        try {
            return Integer.parseInt(req.getParameter(param));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido para: " + param);
        }
    }
    
    // Parse a numeric string param into Double, throwing an IllegalArgumentException if invalid
    public static double parseDoubleParam(HttpServletRequest req, String param) {
        try {
            return Double.parseDouble(req.getParameter(param));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido para: " + param);
        }
    }

    // Forward to the JSPs
    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp")
           .forward(req, resp);
    }
}
