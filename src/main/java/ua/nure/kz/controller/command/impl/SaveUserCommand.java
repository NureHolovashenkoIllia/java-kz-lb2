package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.entity.Role;
import ua.nure.kz.entity.User;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.UserService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SaveUserCommand implements Command {
    private final UserService userService;
    public SaveUserCommand(UserService userService) { this.userService = userService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");

        User user = new User();
        user.setLogin(request.getParameter("login"));
        user.setFullName(request.getParameter("fullName"));
        user.setRole(Role.valueOf(request.getParameter("role")));

        String password = request.getParameter("password");

        String[] teamIdsParam = request.getParameterValues("teamIds");
        List<Integer> teamIds = new ArrayList<>();
        if(teamIdsParam != null) {
            teamIds = Arrays.stream(teamIdsParam)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        }

        if (id != null) {
            user.setId(id);
            userService.updateUser(user, teamIds);
        } else {
            if (password == null || password.isEmpty()) {
                request.setAttribute("error", "Пароль є обов'язковим для нового користувача.");
                request.setAttribute("user", user);
                return "/WEB-INF/views/user-form.jsp";
            }
            user.setPassword(password);
            userService.createUser(user, teamIds);
        }

        return "redirect:/users/list";
    }
}