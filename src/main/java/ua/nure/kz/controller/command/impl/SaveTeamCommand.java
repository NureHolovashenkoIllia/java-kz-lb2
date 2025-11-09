package ua.nure.kz.controller.command.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.nure.kz.controller.command.Command;
import ua.nure.kz.controller.command.util.RequestUtils;
import ua.nure.kz.entity.Team;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;

public class SaveTeamCommand implements Command {
    private final TeamService teamService;
    public SaveTeamCommand(TeamService teamService) { this.teamService = teamService; }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws ServiceException {
        Integer id = RequestUtils.parseId(request, "id");
        String name = request.getParameter("name");

        Team team = new Team();
        team.setName(name);

        if (id != null) {
            team.setId(id);
            teamService.updateTeam(team);
        } else {
            teamService.createTeam(team);
        }
        return "redirect:/teams/list";
    }
}