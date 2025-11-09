package ua.nure.kz.dao.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.dao.TeamDAO;
import ua.nure.kz.entity.Team;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDAOImpl implements TeamDAO {
    private static final Logger logger = LogManager.getLogger(TeamDAOImpl.class);

    private static final String SQL_FIND_ALL_TEAMS = "SELECT id, name FROM teams ORDER BY name";
    private static final String SQL_FIND_TEAM_BY_ID = "SELECT id, name FROM teams WHERE id=?";
    private static final String SQL_INSERT_TEAM = "INSERT INTO teams (name) VALUES (?)";
    private static final String SQL_UPDATE_TEAM = "UPDATE teams SET name=? WHERE id=?";
    private static final String SQL_DELETE_TEAM = "DELETE FROM teams WHERE id=?";

    private Team mapTeam(ResultSet rs) throws SQLException {
        Team team = new Team();
        team.setId(rs.getInt("id"));
        team.setName(rs.getString("name"));
        return team;
    }

    @Override
    public List<Team> findAll(Connection con) throws SQLException {
        List<Team> teams = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL_TEAMS)) {

            while (rs.next()) {
                teams.add(mapTeam(rs));
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при отриманні всіх команд.", e);
            throw e;
        }
        return teams;
    }

    @Override
    public Team findById(Connection con, int id) throws SQLException {
        Team team = null;
        try (PreparedStatement ps = con.prepareStatement(SQL_FIND_TEAM_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    team = mapTeam(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при пошуку команди ID: {}", id, e);
            throw e;
        }
        return team;
    }

    @Override
    public void create(Connection con, Team team) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_TEAM, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, team.getName());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    team.setId(rs.getInt(1));
                } else {
                    throw new SQLException("Помилка: не вдалося отримати ID нової команди.");
                }
            }
            logger.info("DAO: Створено команду: {}", team.getName());
        } catch (SQLException e) {
            logger.error("DAO: Помилка при створенні команди {}.", team.getName(), e);
            throw e;
        }
    }

    @Override
    public void update(Connection con, Team team) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_TEAM)) {
            ps.setString(1, team.getName());
            ps.setInt(2, team.getId());

            if (ps.executeUpdate() == 0) {
                logger.warn("DAO: Не знайдено команду ID: {} для оновлення.", team.getId());
            } else {
                logger.info("DAO: Оновлено команду ID: {}.", team.getId());
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при оновленні команди ID: {}.", team.getId(), e);
            throw e;
        }
    }

    @Override
    public void delete(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_DELETE_TEAM)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                logger.warn("DAO: Не знайдено команду ID: {} для видалення.", id);
            } else {
                logger.info("DAO: Видалено команду ID: {}.", id);
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при видаленні команди ID: {}.", id, e);
            throw e;
        }
    }
}