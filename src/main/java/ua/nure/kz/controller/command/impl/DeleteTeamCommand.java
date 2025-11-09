package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;

public class DeleteTeamCommand implements Command {
    private final TeamService teamService;
    public DeleteTeamCommand(TeamService teamService) { this.teamService = teamService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");
        if (id != null) {
            teamService.deleteTeam(id);
        }
        return "redirect:/teams/list";
    }
}