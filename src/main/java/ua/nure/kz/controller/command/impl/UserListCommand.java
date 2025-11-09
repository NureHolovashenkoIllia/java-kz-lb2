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

public class UserListCommand implements Command {
    private final UserService userService;
    private final TeamService teamService;
    public UserListCommand(UserService userService, TeamService teamService) {
        this.userService = userService;
        this.teamService = teamService;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer teamId = RequestUtils.parseId(request, "teamId");

        List<User> users;
        if (teamId != null) {
            users = userService.getUsersByTeamId(teamId);
            Team team = teamService.getTeamById(teamId);
            request.setAttribute("filterTeam", team);
        } else {
            users = userService.getAllUsers();
        }

        request.setAttribute("userList", users);
        return "/WEB-INF/views/user-list.jsp";
    }
}