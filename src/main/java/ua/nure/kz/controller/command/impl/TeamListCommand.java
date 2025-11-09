package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;

public class TeamListCommand implements Command {
    private final TeamService teamService;
    public TeamListCommand(TeamService teamService) { this.teamService = teamService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        request.setAttribute("teamList", teamService.getAllTeams());
        return "/WEB-INF/views/team-list.jsp";
    }
}