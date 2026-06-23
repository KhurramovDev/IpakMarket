package com.ipakmarkt.service;

import com.ipakmarkt.dto.JwtAuthenticationResponse;
import com.ipakmarkt.dto.SendOtpRequest;
import com.ipakmarkt.dto.VerifyOtpRequest;

public interface AuthService {
    void sendOtp(SendOtpRequest request);
    JwtAuthenticationResponse verifyOtp(VerifyOtpRequest request);
}
