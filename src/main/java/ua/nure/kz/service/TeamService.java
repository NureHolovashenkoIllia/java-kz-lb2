package ua.nure.kz.service;

import ua.nure.kz.entity.Team;
import ua.nure.kz.exception.ServiceException;

import java.util.List;

public interface TeamService {

    List<Team> getAllTeams() throws ServiceException;
    Team getTeamById(int id) throws ServiceException;
    void createTeam(Team team) throws ServiceException;
    void updateTeam(Team team) throws ServiceException;
    void deleteTeam(int id) throws ServiceException;
}