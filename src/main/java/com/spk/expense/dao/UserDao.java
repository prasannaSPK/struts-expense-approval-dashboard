package com.spk.expense.dao;

import com.spk.expense.model.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByUsername(String username);
}
