package com.example.feed.service;

import com.example.feed.bean.*;

public interface AuthService {
	AuthResponse register( RegisterRequest request);

   

    AuthResponse login(LoginRequest request);
}