package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.entity.User;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.UserService;

public class LoginCommand implements Command {
    private final UserService userService;
    public LoginCommand(UserService userService) { this.userService = userService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        String login = request.getParameter("login");
        String pass = request.getParameter("password");

        User user = userService.authenticate(login, pass);

        if (user != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);
            return "redirect:/users/list";
        } else {
            request.setAttribute("error", "Невірний логін або пароль.");
            return "/login.jsp";
        }
    }
}