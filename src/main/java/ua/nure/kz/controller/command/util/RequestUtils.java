package ua.nure.kz.controller.command.util;

import jakarta.servlet.http.HttpServletRequest;

public class RequestUtils {

    public static Integer parseId(HttpServletRequest request, String paramName) {
        String idParam = request.getParameter(paramName);
        if (idParam != null && idParam.matches("\\d+")) {
            try {
                return Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}