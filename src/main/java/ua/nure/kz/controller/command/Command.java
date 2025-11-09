package ua.nure.kz.controller.command;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.exception.ServiceException;
import java.io.IOException;

public interface Command {
    String execute(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException, ServiceException;
}