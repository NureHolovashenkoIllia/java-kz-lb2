package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.entity.Team;
import ua.nure.kz.entity.User;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;
import ua.nure.kz.service.UserService;

import java.util.List;

public class ShowUserFormCommand implements Command {
    private UserService userService;
    private final TeamService teamService;

    public ShowUserFormCommand(TeamService teamService) { this.teamService = teamService; }
    public ShowUserFormCommand(UserService userService, TeamService teamService) {
        this.userService = userService;
        this.teamService = teamService;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");

        if (id != null && userService != null) {
            User user = userService.getUserById(id);
            request.setAttribute("user", user);
        }

        List<Team> allTeams = teamService.getAllTeams();
        request.setAttribute("allTeams", allTeams);

        return "/WEB-INF/views/user-form.jsp";
    }
}