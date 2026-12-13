package com.portfolio.expense.service;

import com.portfolio.expense.dao.UserDao;
import com.portfolio.expense.model.SessionUser;
import com.portfolio.expense.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthService {

    /** Hash of a random string: compared when the user does not exist to keep timing uniform. */
    private static final String DUMMY_HASH = BCrypt.hashpw("timing-equalizer", BCrypt.gensalt(10));

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Optional<SessionUser> authenticate(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> user = userDao.findByUsername(username.trim().toLowerCase());
        String hash = user.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean matches;
        try {
            matches = BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException malformedHash) {
            matches = false;
        }
        return (matches && user.isPresent()) ? Optional.of(SessionUser.from(user.get())) : Optional.empty();
    }
}
