/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : UserController
 * DESCRIPTION:
 *   REST controller for the User Service.
 *   Exposes APIs for user registration, login with JWT token
 *   generation, and user profile retrieval by ID.
 *   Delegates all business logic to UserService.
 *   Swagger annotations are applied for API documentation.
 * ================================================================ */
package com.capg.RechargeHub.controller;

import jakarta.validation.Valid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.capg.RechargeHub.dto.AuthResponse;
import com.capg.RechargeHub.dto.LoginRequest;
import com.capg.RechargeHub.dto.UserRegistrationRequest;
import com.capg.RechargeHub.dto.UserResponse;
import com.capg.RechargeHub.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LogManager.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    // ✅ Register User
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {

        logger.info("Received registration request for email: {}", request.getEmail());

        UserResponse response = userService.registerUser(request);

        logger.info("User registered successfully: {}", response.getEmail());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ✅ Login User
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        logger.info("Login request received for email: {}", request.getEmail());

        AuthResponse response = userService.loginUser(request);

        logger.info("Login successful for email: {}", request.getEmail());

        return ResponseEntity.ok(response);
    }

    // ✅ Get User by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        logger.info("Fetching user with ID: {}", id);

        UserResponse response = userService.getUserById(id);

        logger.info("User fetched successfully: {}", response.getEmail());

        return ResponseEntity.ok(response);
    }
}