package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;

public class ShowTeamDeleteConfirmCommand implements Command {
    private final TeamService teamService;
    public ShowTeamDeleteConfirmCommand(TeamService teamService) { this.teamService = teamService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");
        if (id != null) {
            request.setAttribute("team", teamService.getTeamById(id));
        }
        return "/WEB-INF/views/team-delete.jsp";
    }
}