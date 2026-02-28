package com.medicare.service;

import com.medicare.dto.request.AuthRequest;
import com.medicare.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(AuthRequest.Register request);
    AuthResponse login(AuthRequest.Login request);
}
