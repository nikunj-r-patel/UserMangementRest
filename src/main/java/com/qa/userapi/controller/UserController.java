package com.qa.userapi.controller;

import com.qa.userapi.dto.UserRequest;
import com.qa.userapi.dto.UserPatchRequest;
import com.qa.userapi.exception.UserNotFoundException;
import com.qa.userapi.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management APIs")
public class UserController {

    private final Map<Long, User> users = new HashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    // ===================== GET ALL USERS =====================
    @Operation(summary = "Get all users")
    @GetMapping
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // ===================== GET USER BY ID =====================
    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
        User user = users.get(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return ResponseEntity.ok(user);
    }

    // ===================== CREATE USER =====================
    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody UserRequest request) {
        // Check duplicate email
        boolean emailExists = users.values().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(request.getEmail()));
        if (emailExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        User user = new User(
                idGen.getAndIncrement(),
                request.getName(),
                request.getEmail(),
                request.getRole(),
                request.isActive(),
                LocalDateTime.now()
        );

        users.put(user.getId(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    // ===================== UPDATE USER =====================
    @Operation(summary = "Update user completely")
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserRequest request) {

        User existingUser = users.get(id);
        if (existingUser == null) {
            throw new UserNotFoundException(id);
        }

        existingUser.setName(request.getName());
        existingUser.setEmail(request.getEmail());
        existingUser.setRole(request.getRole());
        existingUser.setActive(request.isActive());
        users.put(id, existingUser);

        return ResponseEntity.ok(existingUser);
    }

    // ===================== PATCH USER =====================
    @Operation(summary = "Partially update a user",
            description = "Update one or more fields of the user. Fields not provided remain unchanged.")
    @PatchMapping("/{id}")
    public ResponseEntity<User> patchUser(
            @PathVariable("id") Long id,
            @RequestBody UserPatchRequest request) {

        User existingUser = users.get(id);
        if (existingUser == null) {
            throw new UserNotFoundException(id);
        }

        // Update only non-null fields
        if (request.getName() != null) {
            existingUser.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existingUser.setEmail(request.getEmail());
        }
        if (request.getRole() != null) {
            existingUser.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            existingUser.setActive(request.getActive());
        }

        users.put(id, existingUser);
        return ResponseEntity.ok(existingUser);
    }

    // ===================== DELETE USER =====================
    @Operation(summary = "Delete user by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        if (!users.containsKey(id)) {
            throw new UserNotFoundException(id);
        }
        users.remove(id);
        return ResponseEntity.noContent().build();
    }
}
