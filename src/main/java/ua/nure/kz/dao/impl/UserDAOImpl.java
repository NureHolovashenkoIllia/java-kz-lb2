package ua.nure.kz.dao.impl;

import ua.nure.kz.dao.UserDAO;
import ua.nure.kz.entity.Role;
import ua.nure.kz.entity.Team;
import ua.nure.kz.entity.User;
import java.sql.*;
import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserDAOImpl implements UserDAO {
    private static final Logger logger = LogManager.getLogger(UserDAOImpl.class);

    private static final String SQL_FIND_USER_BY_LOGIN =
            "SELECT * FROM users WHERE login=?";
    private static final String SQL_FIND_USER_BY_ID =
            "SELECT u.*, t.id AS team_id, t.name AS team_name " +
                    "FROM users u " +
                    "LEFT JOIN user_teams ut ON u.id = ut.user_id " +
                    "LEFT JOIN teams t ON ut.team_id = t.id WHERE u.id=? ORDER BY t.name";
    private static final String SQL_FIND_ALL_USERS_WITH_TEAMS =
            "SELECT u.*, t.id AS team_id, t.name AS team_name " +
                    "FROM users u " +
                    "LEFT JOIN user_teams ut ON u.id = ut.user_id " +
                    "LEFT JOIN teams t ON ut.team_id = t.id ORDER BY u.id, t.name";
    private static final String SQL_INSERT_USER =
            "INSERT INTO users (login, password, full_name, role) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE_USER =
            "UPDATE users SET full_name=?, role=? WHERE id=?";
    private static final String SQL_DELETE_USER =
            "DELETE FROM users WHERE id=?";
    private static final String SQL_INSERT_USER_TEAM =
            "INSERT INTO user_teams (user_id, team_id) VALUES (?, ?)";
    private static final String SQL_DELETE_USER_TEAMS =
            "DELETE FROM user_teams WHERE user_id = ?";
    private static final String SQL_FIND_USERS_BY_TEAM_ID =
            "SELECT u.*, t.id AS team_id, t.name AS team_name " +
                    "FROM users u " +
                    "JOIN user_teams filter_ut ON u.id = filter_ut.user_id AND filter_ut.team_id = ? " +
                    "LEFT JOIN user_teams ut ON u.id = ut.user_id " +
                    "LEFT JOIN teams t ON ut.team_id = t.id " +
                    "ORDER BY u.id, t.name";

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setLogin(rs.getString("login"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(Role.valueOf(rs.getString("role")));
        return user;
    }

    @Override
    public User findByLogin(Connection con, String login) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_FIND_USER_BY_LOGIN)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Помилка при пошуку користувача за логіном: {}", login, e);
            throw e;
        }
        return null;
    }

    @Override
    public List<User> findAll(Connection con) throws SQLException {
        Map<Integer, User> userMap = new LinkedHashMap<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SQL_FIND_ALL_USERS_WITH_TEAMS)) {

            while (rs.next()) {
                int userId = rs.getInt("id");
                User user = userMap.computeIfAbsent(userId, k -> {
                    try {
                        User u = mapUser(rs);
                        u.setTeams(new ArrayList<>());
                        return u;
                    } catch (SQLException e) {
                        logger.error("Помилка мапінгу користувача", e);
                        return null;
                    }
                });

                int teamId = rs.getInt("team_id");
                String teamName = rs.getString("team_name");
                if (user != null && teamId != 0 && teamName != null) {
                    user.getTeams().add(new Team(teamId, teamName));
                }
            }
        } catch (SQLException e) {
            logger.error("Помилка при отриманні всіх користувачів з командами.", e);
            throw e;
        }
        return new ArrayList<>(userMap.values());
    }

    @Override
    public User findById(Connection con, int id) throws SQLException {
        User user = null;
        try (PreparedStatement ps = con.prepareStatement(SQL_FIND_USER_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    if (user == null) {
                        user = mapUser(rs);
                        user.setTeams(new ArrayList<>());
                    }
                    int teamId = rs.getInt("team_id");
                    String teamName = rs.getString("team_name");
                    if (teamId != 0 && teamName != null) {
                        user.getTeams().add(new Team(teamId, teamName));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Помилка при пошуку користувача за ID: {}", id, e);
            throw e;
        }
        return user;
    }

    @Override
    public void create(Connection con, User user) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().name());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                } else {
                    throw new SQLException("Помилка: не вдалося отримати ID користувача.");
                }
            }
            logger.info("DAO: Створено користувача з ID: {}", user.getId());

        } catch (SQLException e) {
            logger.error("DAO: Помилка при вставці користувача {}", user.getLogin(), e);
            throw e;
        }
    }

    @Override
    public void setTeams(Connection con, int userId, List<Integer> teamIds) throws SQLException {
        try (PreparedStatement psDelete = con.prepareStatement(SQL_DELETE_USER_TEAMS)) {
            psDelete.setInt(1, userId);
            psDelete.executeUpdate();
        } catch (SQLException e) {
            logger.error("DAO: Помилка при видаленні існуючих зв'язків для користувача ID: {}", userId, e);
            throw e;
        }

        if (teamIds != null && !teamIds.isEmpty()) {
            try (PreparedStatement psInsert = con.prepareStatement(SQL_INSERT_USER_TEAM)) {
                for (Integer teamId : teamIds) {
                    psInsert.setInt(1, userId);
                    psInsert.setInt(2, teamId);
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
                logger.info("DAO: Оновлено зв'язки з командами для користувача ID: {}", userId);
            } catch (SQLException e) {
                logger.error("DAO: Помилка при вставці нових зв'язків для користувача ID: {}", userId, e);
                throw e;
            }
        }
    }


    @Override
    public void update(Connection con, User user) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_USER)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getRole().name());
            ps.setInt(3, user.getId());

            if (ps.executeUpdate() == 0) {
                logger.warn("DAO: Не знайдено користувача ID: {} для оновлення.", user.getId());
            } else {
                logger.info("DAO: Оновлено дані користувача ID: {}", user.getId());
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при оновленні користувача ID: {}", user.getId(), e);
            throw e;
        }
    }

    @Override
    public void delete(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_DELETE_USER)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                logger.warn("DAO: Не знайдено користувача ID: {} для видалення.", id);
            } else {
                logger.info("DAO: Видалено користувача ID: {}", id);
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка при видаленні користувача ID: {}", id, e);
            throw e;
        }
    }

    @Override
    public List<User> findUsersByTeamId(Connection con, int teamId) throws SQLException {
        Map<Integer, User> userMap = new LinkedHashMap<>();

        try (PreparedStatement ps = con.prepareStatement(SQL_FIND_USERS_BY_TEAM_ID)) {
            ps.setInt(1,  teamId);

            logger.debug("DAO: Пошук користувачів для команди ID: {}", teamId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int userId = rs.getInt("id");

                    User user = userMap.computeIfAbsent(userId, k -> {
                        try {
                            User u = mapUser(rs);
                            u.setTeams(new ArrayList<>());
                            return u;
                        } catch (SQLException e) {
                            logger.error("Помилка мапінгу користувача в findUsersByTeamId", e);
                            return null;
                        }
                    });

                    int currentTeamId = rs.getInt("team_id");
                    String teamName = rs.getString("team_name");

                    if (user != null && currentTeamId != 0 && teamName != null) {
                        user.getTeams().add(new Team(currentTeamId, teamName));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("DAO: Помилка отримання користувачів, які належать до команди з ID: {}", teamId, e);
            throw e;
        }
        return new ArrayList<>(userMap.values());
    }
}