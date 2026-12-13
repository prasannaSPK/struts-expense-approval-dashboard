package com.portfolio.expense.service;

import com.portfolio.expense.dao.UserDao;
import com.portfolio.expense.model.Role;
import com.portfolio.expense.model.SessionUser;
import com.portfolio.expense.model.User;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final UserDao userDao = mock(UserDao.class);
    private final AuthService authService = new AuthService(userDao);

    private void givenUser(String username, String password, Role role) {
        when(userDao.findByUsername(username)).thenReturn(Optional.of(
                new User(7, username, BCrypt.hashpw(password, BCrypt.gensalt(4)), "Test User", username + "@example.com", role)));
    }

    @Test
    void correctPasswordAuthenticatesWithoutLeakingHash() {
        givenUser("alice", "S3cret!", Role.EMPLOYEE);

        Optional<SessionUser> user = authService.authenticate("  Alice ", "S3cret!");

        assertThat(user).isPresent();
        assertThat(user.get().getRole()).isEqualTo(Role.EMPLOYEE);
        assertThat(user.get().getUsername()).isEqualTo("alice");
    }

    @Test
    void wrongPasswordFails() {
        givenUser("alice", "S3cret!", Role.EMPLOYEE);
        assertThat(authService.authenticate("alice", "nope")).isEmpty();
    }

    @Test
    void unknownUserFails() {
        when(userDao.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThat(authService.authenticate("ghost", "whatever")).isEmpty();
    }

    @Test
    void blankInputFails() {
        assertThat(authService.authenticate("", "x")).isEmpty();
        assertThat(authService.authenticate("alice", "")).isEmpty();
        assertThat(authService.authenticate(null, null)).isEmpty();
    }
}
