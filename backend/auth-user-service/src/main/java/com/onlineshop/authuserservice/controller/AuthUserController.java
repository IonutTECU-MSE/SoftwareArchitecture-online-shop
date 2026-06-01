package com.onlineshop.authuserservice.controller;

import com.onlineshop.authuserservice.dto.LoginRequest;
import com.onlineshop.authuserservice.dto.RegisterRequest;
import com.onlineshop.authuserservice.dto.UserResponse;
import com.onlineshop.authuserservice.service.AuthUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthUserController {
    private final AuthUserService authUserService;

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return authUserService.register(request);
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        return authUserService.login(request);
    }

    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Long id){
        return authUserService.getUserById(id);
    }

    @GetMapping("/users")
        public List<UserResponse> getAllUsers(){
            return authUserService.getAllUsers();
        }
    }


