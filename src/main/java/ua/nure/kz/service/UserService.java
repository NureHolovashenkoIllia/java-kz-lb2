package ua.nure.kz.service;

import ua.nure.kz.entity.User;
import ua.nure.kz.exception.ServiceException;

import java.util.List;

public interface UserService {

    User authenticate(String login, String password) throws ServiceException;
    List<User> getAllUsers() throws ServiceException;
    User getUserById(int id) throws ServiceException;
    void createUser(User user, List<Integer> teamIds) throws ServiceException;
    void updateUser(User user, List<Integer> teamIds) throws ServiceException;
    void deleteUser(int id) throws ServiceException;
    List<User> getUsersByTeamId(int teamId) throws ServiceException;
}