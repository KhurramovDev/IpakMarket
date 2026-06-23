package com.ipakmarkt.service.impl;

import com.ipakmarkt.dto.JwtAuthenticationResponse;
import com.ipakmarkt.dto.SendOtpRequest;
import com.ipakmarkt.dto.VerifyOtpRequest;
import com.ipakmarkt.entity.Language;
import com.ipakmarkt.entity.OtpCode;
import com.ipakmarkt.entity.User;
import com.ipakmarkt.entity.UserRole;
import com.ipakmarkt.repository.OtpCodeRepository;
import com.ipakmarkt.repository.UserRepository;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.security.JwtTokenProvider;
import com.ipakmarkt.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final OtpCodeRepository otpCodeRepository;
    private final JwtTokenProvider tokenProvider;
    private final JavaMailSender mailSender;
    private final int otpExpirationMinutes;

    public AuthServiceImpl(
            UserRepository userRepository,
            OtpCodeRepository otpCodeRepository,
            JwtTokenProvider tokenProvider,
            JavaMailSender mailSender,
            @Value("${app.otp.expirationMinutes}") int otpExpirationMinutes) {
        this.userRepository = userRepository;
        this.otpCodeRepository = otpCodeRepository;
        this.tokenProvider = tokenProvider;
        this.mailSender = mailSender;
        this.otpExpirationMinutes = otpExpirationMinutes;
    }

    @Override
    @Transactional
    public void sendOtp(SendOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        
        // 1. Ensure user exists (or create a guest/unverified profile)
        if (!userRepository.existsByEmail(email)) {
            User newUser = User.builder()
                    .email(email)
                    .role(UserRole.CUSTOMER)
                    .preferredLanguage(Language.UZ)
                    .isEmailVerified(false)
                    .build();
            userRepository.save(newUser);
            logger.info("Created new unverified user for email: {}", email);
        }

        // 2. Generate a 6-digit OTP code
        String code = generateRandomCode(6);

        // 3. Save OTP details
        OtpCode otpCode = OtpCode.builder()
                .email(email)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpirationMinutes))
                .isUsed(false)
                .build();
        otpCodeRepository.save(otpCode);

        // 4. Print to log (simulating Email gateway / Console fallback)
        logger.info("**************************************************");
        logger.info("[EMAIL GATEWAY] Sending OTP code: {} to email: {}", code, email);
        logger.info("**************************************************");

        // 5. Try sending real email via SMTP
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("test@ipakmarkt.uz");
            message.setTo(email);
            message.setSubject("IpakMarket - Tasdiqlash kodi");
            message.setText("Sizning bir martalik tasdiqlash kodingiz: " + code);
            mailSender.send(message);
            logger.info("Email sent successfully to {}", email);
        } catch (Exception e) {
            logger.warn("Could not send email via SMTP (using console logs fallback). Error: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public JwtAuthenticationResponse verifyOtp(VerifyOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String code = request.getCode();

        // 1. Validate OTP
        OtpCode otpCode = otpCodeRepository.findTopByEmailAndCodeAndIsUsedFalseOrderByExpiresAtDesc(email, code)
                .orElseThrow(() -> new IllegalArgumentException("Invalid OTP code or email address"));

        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP code has expired");
        }

        // 2. Mark OTP as used
        otpCode.setUsed(true);
        otpCodeRepository.save(otpCode);

        // 3. Mark user as verified
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        // 4. Generate tokens
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = tokenProvider.generateAccessToken(userDetails);
        String refreshToken = tokenProvider.generateRefreshToken(userDetails);

        return new JwtAuthenticationResponse(accessToken, refreshToken);
    }

    private String generateRandomCode(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
