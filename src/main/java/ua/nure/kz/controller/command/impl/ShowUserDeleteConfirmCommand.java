package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.UserService;

public class ShowUserDeleteConfirmCommand implements Command {
    private final UserService userService;
    public ShowUserDeleteConfirmCommand(UserService userService) { this.userService = userService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");
        if (id != null) {
            request.setAttribute("user", userService.getUserById(id));
        }
        return "/WEB-INF/views/user-delete.jsp";
    }
}
