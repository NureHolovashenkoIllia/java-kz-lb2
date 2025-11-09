package ua.nure.kz.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ua.nure.kz.dao.UserDAO;
import ua.nure.kz.dao.impl.UserDAOImpl;
import ua.nure.kz.entity.User;
import ua.nure.kz.exception.ServiceException;
import ua.nure.kz.service.UserService;
import ua.nure.kz.util.DBConnection;
import ua.nure.kz.util.SecurityUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class UserServiceImpl implements UserService {

    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);
    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    public User authenticate(String login, String password) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            User user = userDAO.findByLogin(con, login);

            if (user != null && SecurityUtils.checkPassword(password, user.getPassword())) {
                logger.info("Користувач {} успішно аутентифікований.", login);
                return user;
            }
        } catch (SQLException e) {
            logger.error("Service: Помилка аутентифікації для {}", login, e);
            throw new ServiceException("Помилка підключення до БД при аутентифікації.", e);
        } finally {
            DBConnection.close(con);
        }
        logger.warn("Невдала спроба аутентифікації для {}", login);
        return null;
    }

    @Override
    public List<User> getAllUsers() throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return userDAO.findAll(con);
        } catch (SQLException e) {
            logger.error("Service: Помилка при отриманні списку користувачів.", e);
            throw new ServiceException("Помилка завантаження користувачів.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public User getUserById(int id) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return userDAO.findById(con, id);
        } catch (SQLException e) {
            logger.error("Service: Помилка при отриманні користувача ID: {}", id, e);
            throw new ServiceException("Помилка завантаження користувача.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public void createUser(User user, List<Integer> teamIds) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String plainPassword = user.getPassword();
            String hashedPassword = SecurityUtils.hashPassword(plainPassword);
            user.setPassword(hashedPassword);

            userDAO.create(con, user);
            userDAO.setTeams(con, user.getId(), teamIds);
            con.commit();
            logger.info("Service: Успішно створено користувача {}", user.getLogin());
        } catch (SQLException e) {
            logger.error("Service: Помилка транзакції при створенні користувача {}. Відкат...", user.getLogin(), e);
            rollback(con);
            throw new ServiceException("Не вдалося створити користувача.", e);
        } finally {
            close(con);
        }
    }

    @Override
    public void updateUser(User user, List<Integer> teamIds) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            userDAO.update(con, user);
            userDAO.setTeams(con, user.getId(), teamIds);
            con.commit();
            logger.info("Service: Успішно оновлено користувача ID: {}", user.getId());
        } catch (SQLException e) {
            logger.error("Service: Помилка транзакції при оновленні користувача ID: {}. Відкат...", user.getId(), e);
            rollback(con);
            throw new ServiceException("Не вдалося оновити користувача.", e);
        } finally {
            close(con);
        }
    }

    @Override
    public void deleteUser(int id) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            userDAO.delete(con, id);
            logger.info("Service: Успішно видалено користувача ID: {}", id);
        } catch (SQLException e) {
            logger.error("Service: Помилка при видаленні користувача ID: {}.", id, e);
            throw new ServiceException("Не вдалося видалити користувача.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    @Override
    public List<User> getUsersByTeamId(int teamId) throws ServiceException {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return userDAO.findUsersByTeamId(con, teamId);
        } catch (SQLException e) {
            logger.error("Service: Помилка при отриманні користувачів для команди ID: {}", teamId, e);
            throw new ServiceException("Помилка завантаження користувачів по команді.", e);
        } finally {
            DBConnection.close(con);
        }
    }

    private void rollback(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                logger.fatal("Помилка відкату транзакції.", e);
            }
        }
    }

    private void close(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Не вдалося відновити AutoCommit.", e);
            }
            DBConnection.close(con);
        }
    }
}