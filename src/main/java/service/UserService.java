package service;

import dao.UserDao;
import exception.UserNotFoundException;
import model.User;
import validation.UserValidator;

import java.util.List;

public class UserService {
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(String name, String email, int age) {
        UserValidator.validateUserInput(name, email, age);
        User user = new User(name.trim(), UserValidator.normalizeEmail(email), age);
        return userDao.save(user);
    }

    public User getById(Long id) {
        return userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public User updateUser(Long id, String name, String email, int age) {
        UserValidator.validateUserInput(name, email, age);
        User existing = getById(id);
        existing.setName(name.trim());
        existing.setEmail(UserValidator.normalizeEmail(email));
        existing.setAge(age);
        return userDao.update(existing);
    }

    public boolean deleteUser(Long id) {
        UserValidator.validateId(id);
        return userDao.deleteById(id);
    }

    public void ensureExists(Long id) {
        getById(id);
    }
}
