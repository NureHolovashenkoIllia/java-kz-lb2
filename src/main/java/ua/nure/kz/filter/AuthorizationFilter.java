package ua.nure.kz.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.entity.Role;
import ua.nure.kz.entity.User;

import java.io.IOException;
import java.util.Set;

public class AuthorizationFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(AuthorizationFilter.class);

    private static final Set<String> ADMIN_PATHS = Set.of(
            "/users/add",
            "/users/edit",
            "/users/save",
            "/users/delete",
            "/users/deleteConfirm",

            "/teams/list",
            "/teams/add",
            "/teams/edit",
            "/teams/save",
            "/teams/delete",
            "/teams/deleteConfirm"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String path = httpRequest.getServletPath();

        if (!isAdminPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            logger.warn("Доступ до адмінського шляху {} без сесії.", path);
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        if (currentUser.getRole() == Role.ADMIN) {
            chain.doFilter(request, response);
        } else {
            logger.warn("Користувач (USER) {} намагався отримати доступ до адмін-сторінки {}",
                    currentUser.getLogin(), path);

            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ заборонено");
        }
    }

    private boolean isAdminPath(String path) {
        return ADMIN_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void destroy() {}
}