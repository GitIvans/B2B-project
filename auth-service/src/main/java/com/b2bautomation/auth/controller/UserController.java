package com.b2bautomation.auth.controller;

import com.b2bautomation.auth.dto.AuthUserResponse;
import com.b2bautomation.auth.dto.CreateUserRequest;
import com.b2bautomation.auth.dto.UserResponse;
import com.b2bautomation.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/by-username/{username}")
    public UserResponse getUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByUsername(username);
    }

    @GetMapping("/authentication/{username}")
    public AuthUserResponse getAuthUserByUsername(@PathVariable("username") String username) {
        return userService.getAuthUserByUsername(username);
    }
}
