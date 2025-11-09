package ua.nure.kz.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.dao.TeamDAO;
import ua.nure.kz.dao.impl.TeamDAOImpl;
import ua.nure.kz.entity.Team;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.TeamService;
import ua.nure.kz.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TeamServiceImpl implements TeamService {

    private static final Logger logger = LogManager.getLogger(TeamServiceImpl.class);
    private final TeamDAO teamDAO = new TeamDAOImpl();

    @Override
    public List<Team> getAllTeams() throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return teamDAO.findAll(con);
        } catch (SQLException e) {
            logger.error("Service: Помилка при отриманні списку команд.", e);
            throw new ServiceException("Помилка завантаження команд.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public Team getTeamById(int id) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return teamDAO.findById(con, id);
        } catch (SQLException e) {
            logger.error("Service: Помилка при отриманні команди ID: {}", id, e);
            throw new ServiceException("Помилка завантаження команди.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public void createTeam(Team team) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            teamDAO.create(con, team);
            logger.info("Service: Успішно створено команду {}", team.getName());
        } catch (SQLException e) {
            logger.error("Service: Помилка при створенні команди {}.", team.getName(), e);
            throw new ServiceException("Не вдалося створити команду.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public void updateTeam(Team team) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            teamDAO.update(con, team);
            logger.info("Service: Успішно оновлено команду ID: {}", team.getId());
        } catch (SQLException e) {
            logger.error("Service: Помилка при оновленні команди ID: {}", team.getId(), e);
            throw new ServiceException("Не вдалося оновити команду.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public void deleteTeam(int id) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            teamDAO.delete(con, id);
            logger.info("Service: Успішно видалено команду ID: {}", id);
        } catch (SQLException e) {
            logger.error("Service: Помилка при видаленні команди ID: {}.", id, e);
            throw new ServiceException("Не вдалося видалити команду.", e);
        } finally {
            DBConnection.close(con);
        }
    }
}