package ua.nure.kz.dao;

import ua.nure.kz.entity.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    User findByLogin(Connection con, String login) throws SQLException;
    List<User> findAll(Connection con) throws SQLException;
    User findById(Connection con, int id) throws SQLException;

    void create(Connection con, User user) throws SQLException;
    void update(Connection con, User user) throws SQLException;
    void delete(Connection con, int id) throws SQLException;

    void setTeams(Connection con, int userId, List<Integer> teamIds) throws SQLException;
    List<User> findUsersByTeamId(Connection con, int teamId) throws SQLException;
}