package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.User;

/**
 * Interface for User DAO operations.
 */
public interface UserDAO {
    User findByEmail(String email);
    User findById(int id);
    List<User> findAllActive();
    void save(User user);
    void update(User user);
    void delete(int id);
}