package com.makc.bankrest.auth.service;

import com.makc.bankrest.auth.dto.AuthResponse;
import com.makc.bankrest.auth.dto.LoginRequest;
import com.makc.bankrest.auth.dto.RegisterRequest;

/**
 * Service interface for authentication operations.
 */
public interface AuthService {

    /**
     * Authenticates a user and returns JWT token.
     *
     * @param request login request
     * @return authentication response with token
     */
    AuthResponse login(LoginRequest request);

    /**
     * Registers a new user.
     *
     * @param request registration request
     * @return authentication response with token
     */
    AuthResponse register(RegisterRequest request);
}