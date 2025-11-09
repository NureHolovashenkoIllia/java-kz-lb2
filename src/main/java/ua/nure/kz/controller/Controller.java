package ua.nure.kz.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.CommandFactory;
import ua.nure.kz.exception.ServiceException;
import java.io.IOException;

@WebServlet("/")
public class Controller extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(Controller.class);
    private CommandFactory commandFactory;

    @Override
    public void init() {
        commandFactory = CommandFactory.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        logger.debug("Обробка запиту для шляху: {}", path);

        Command command = commandFactory.getCommand(path);
        if (command == null) {
            logger.warn("Команду для шляху {} не знайдено.", path);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Сторінку не знайдено");
            return;
        }

        try {
            String viewPath = command.execute(request, response);

            if (viewPath == null) {
                logger.warn("Команда {} повернула null.", path);
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            } else if (viewPath.startsWith("redirect:")) {
                String redirectUrl = viewPath.substring("redirect:".length());
                logger.debug("Виконання PRG, redirect на: {}", redirectUrl);
                response.sendRedirect(request.getContextPath() + redirectUrl);
            } else {
                logger.debug("Виконання Command, forward на: {}", viewPath);
                RequestDispatcher dispatcher = request.getRequestDispatcher(viewPath);
                dispatcher.forward(request, response);
            }
        } catch (ServiceException e) {
            logger.error("Помилка сервісного шару при виконанні команди {}", path, e);
            request.setAttribute("errorMessage", "Помилка на сервері: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Критична помилка при виконанні команди {}", path, e);
            request.setAttribute("errorMessage", "Виникла неочікувана помилка.");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        }
    }
}