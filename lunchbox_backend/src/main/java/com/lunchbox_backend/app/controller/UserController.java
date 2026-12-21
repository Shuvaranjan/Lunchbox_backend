package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.dto.ApiResponse;
import com.lunchbox_backend.app.model.Users;
import com.lunchbox_backend.app.service.UsersServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UsersServices usersServices;

    @PostMapping
    public ResponseEntity<ApiResponse<Users>> createUser(@RequestBody Users user) {
        Users created = usersServices.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Users>> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("User fetched", usersServices.getUserById(id)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<Users>> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(ApiResponse.success("User fetched", usersServices.getUserByEmail(email)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Users>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success("All users fetched", usersServices.getAllUsers()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Users>> updateUser(@PathVariable String id, @RequestBody Users user) {
        return ResponseEntity.ok(ApiResponse.success("User updated", usersServices.updateUser(id, user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        usersServices.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}