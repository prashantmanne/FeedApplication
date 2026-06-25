package com.example.feed.serviceImpl;

import org.springframework.security.crypto.password.
PasswordEncoder;

import org.springframework.stereotype.Service;

import com.example.feed.bean.*;
import com.example.feed.entity.Role;
import com.example.feed.entity.User;
import com.example.feed.repositary.UserRepository;
import com.example.feed.service.AuthService;
import com.example.feed.util.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl
        implements AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    
    		@Override
    		public AuthResponse register(
    		        RegisterRequest request) {

    		    if(userRepository.findByUsername(
    		            request.getUsername()).isPresent()) {

    		        return new AuthResponse(
    		                null,
    		                null,
    		                "Username Already Exists"
    		        );
    		    }

    		    if(userRepository.findByPhoneNumber(
    		            request.getPhoneNumber()).isPresent()) {

    		        return new AuthResponse(
    		                null,
    		                null,
    		                "Phone Number Already Exists"
    		        );
    		    }
    		    Role role = Role.USER;
    		    if ("admin".equalsIgnoreCase(
    		            request.getUsername())) {

    		        role = Role.ADMIN;
    		    }
    		    if ("admin1".equalsIgnoreCase(
    		            request.getUsername())) {

    		        role = Role.ADMIN;
    		    }

    		    User user = User.builder()

    		            .name(request.getName())

    		            .username(request.getUsername())

    		            .phoneNumber(request.getPhoneNumber())

    		            .password(
    		                    passwordEncoder.encode(
    		                            request.getPassword()
    		                    )
    		            )

    		            .role(role)

    		            .build();

    		    User savedUser =
    		            userRepository.save(user);

    		    // GENERATE TOKEN

    		    String token =
    		            jwtUtil.generateToken(
    		                    savedUser.getUsername()
    		            );

    		    return new AuthResponse(
    		            token,
    		            savedUser.getRole().name(),
    		            "Registration Successful"
    		    );
    		}
    	


    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByUsernameOrPhoneNumber(
                        request.getUsernameOrPhone(),
                        request.getUsernameOrPhone())
                .orElseThrow(() ->
                        new RuntimeException(
                                "User Not Found"));

        boolean matches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword());

        if(!matches) {

            return new AuthResponse(
                    null,
                    null,
                    "Invalid Password");
        }

        String token =
                jwtUtil.generateToken(
                        user.getUsername());

        return new AuthResponse(
                token,
                user.getRole().name(),
                "Login Successful"
        );
    }
}