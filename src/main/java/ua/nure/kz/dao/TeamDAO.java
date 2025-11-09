package ua.nure.kz.dao;

import ua.nure.kz.entity.Team;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface TeamDAO {

    List<Team> findAll(Connection con) throws SQLException;
    Team findById(Connection con, int id) throws SQLException;
    void create(Connection con, Team team) throws SQLException;
    void update(Connection con, Team team) throws SQLException;
    void delete(Connection con, int id) throws SQLException;
}