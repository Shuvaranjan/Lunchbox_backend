package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.exception.ResourceNotFoundException;
import com.lunchbox_backend.app.model.Users;
import com.lunchbox_backend.app.repository.UserRepository;
import com.lunchbox_backend.app.service.UsersServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsersServiceImpl implements UsersServices {

    private final UserRepository userRepository;

    @Override
    public Users createUser(Users user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    @Override
    public Users getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public Users getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    public List<Users> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Users updateUser(String id, Users updatedUser) {
        Users existingUser = getUserById(id);
        existingUser.setName(updatedUser.getName());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());
        if (updatedUser.getRole() != null) {
            existingUser.setRole(updatedUser.getRole());
        }
        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(String id) {
        Users existingUser = getUserById(id);
        userRepository.delete(existingUser);
    }
}