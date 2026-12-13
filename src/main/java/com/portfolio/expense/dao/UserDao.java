package com.portfolio.expense.dao;

import com.portfolio.expense.model.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByUsername(String username);
}
