package com.example.feed.controller;

import org.springframework.web.bind.annotation.*;

import com.example.feed.bean.*;
import com.example.feed.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    		@PostMapping("/register")
    		public AuthResponse register(
    		        @RequestBody RegisterRequest request) {

    		    return authService.register(request);
    		}
    		


  
    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}