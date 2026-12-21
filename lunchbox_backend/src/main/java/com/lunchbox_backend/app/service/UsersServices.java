package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.Users;
import java.util.List;

public interface UsersServices {
    Users createUser(Users user);
    Users getUserById(String id);
    Users getUserByEmail(String email);
    List<Users> getAllUsers();
    Users updateUser(String id, Users user);
    void deleteUser(String id);
}