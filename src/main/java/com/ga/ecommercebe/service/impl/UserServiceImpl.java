package com.ga.ecommercebe.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.ga.ecommercebe.dto.user.SendEmailDto;
import com.ga.ecommercebe.dto.user.PasswordResetConfirmDto;
import com.ga.ecommercebe.dto.user.PasswordResetRequestDto;
import com.ga.ecommercebe.dto.user.UpdateProfileRequestDto;
import com.ga.ecommercebe.exception.LoginFailedException;
import com.ga.ecommercebe.model.Token;
import com.ga.ecommercebe.model.User;
import com.ga.ecommercebe.repository.TokenRepository;
import com.ga.ecommercebe.repository.UserRepository;
import com.ga.ecommercebe.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;
    private KafkaTemplate<String, String> kafkaTemplate; //Key -> Topic, Value -> Event
    private ObjectMapper objectMapper;

    public UserServiceImpl(BCryptPasswordEncoder bCryptPasswordEncoder,
                           UserRepository userRepository,
                           TokenRepository tokenRepository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public Token login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new LoginFailedException("Invalid email or password");
        }

        User user = optionalUser.get();

        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new LoginFailedException("Invalid email or password");
        }

        Token token = new Token();
        token.setValue(RandomStringUtils.randomAlphanumeric(128));
        token.setUser(user);

        LocalDate localDate = LocalDate.now().plusDays(30);
        Date expiryDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        token.setExpiryAt(expiryDate);

        return tokenRepository.save(token);
    }

    @Override
    public User signUp(String name, String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(bCryptPasswordEncoder.encode(password));

        // Save user first, then send email asynchronously
        User savedUser = userRepository.save(user);

        // Send welcome email asynchronously via Kafka with error handling
        try {
            SendEmailDto emailDto = new SendEmailDto();
            emailDto.setSubject("Welcome to Scaler!!");
            emailDto.setBody("Happy to have you onboard.");
            emailDto.setEmail(email);

            kafkaTemplate.send(
                    "sendEmail",
                    objectMapper.writeValueAsString(emailDto)
            );
            log.info("Welcome email sent to Kafka for user: {}", email);
        } catch (Exception e) {
            // Log error but don't fail user creation
            log.error("Failed to send welcome email via Kafka for user: {}. Error: {}", email, e.getMessage());
        }

        return savedUser;
    }

    @Override
    public User validateToken(String tokenValue) {
        Optional<Token> optionalToken = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                tokenValue,
                false,
                new Date()
        );

        return optionalToken.map(Token::getUser).orElse(null);
    }

    @Override
    public void logOut(String tokenValue) {
        Optional<Token> optionalToken = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                tokenValue,
                false,
                new Date()
        );

        if (optionalToken.isPresent()) {
            Token token = optionalToken.get();
            token.setDeleted(true);
            tokenRepository.save(token);
        }
    }
    
    @Override
    public User updateProfile(User user, UpdateProfileRequestDto request) {
        log.info("Updating profile for user {}", user.getId());
        
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        
        User updatedUser = userRepository.save(user);
        log.info("Profile updated successfully for user {}", user.getId());
        
        return updatedUser;
    }
    
    @Override
    public void requestPasswordReset(PasswordResetRequestDto request) {
        log.info("Password reset requested for email: {}", request.getEmail());
        
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            log.warn("Password reset requested for non-existent email: {}", request.getEmail());
            return; // Don't reveal if email exists
        }
        
        User user = userOpt.get();
        
        // Create password reset token
        Token resetToken = new Token();
        resetToken.setValue(RandomStringUtils.randomAlphanumeric(32));
        resetToken.setUser(user);
        
        // Set expiry to 1 hour
        LocalDate localDate = LocalDate.now();
        Date expiryDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().plusSeconds(3600));
        resetToken.setExpiryAt(expiryDate);
        
        tokenRepository.save(resetToken);
        
        // Send password reset email
        SendEmailDto emailDto = new SendEmailDto();
        emailDto.setEmail(user.getEmail());
        emailDto.setSubject("Password Reset Request");
        emailDto.setBody("Click the following link to reset your password: " +
                "http://localhost:7070/users/reset-password?token=" + resetToken.getValue());
        
        try {
            kafkaTemplate.send("sendEmail", objectMapper.writeValueAsString(emailDto));
            log.info("Password reset email sent for user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send password reset email", e);
        }
    }
    
    @Override
    public void resetPassword(PasswordResetConfirmDto request) {
        log.info("Confirming password reset with token");
        
        Optional<Token> tokenOpt = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                request.getToken(), false, new Date());
        
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired reset token");
        }
        
        Token resetToken = tokenOpt.get();
        User user = resetToken.getUser();
        
        // Update password
        user.setPassword(bCryptPasswordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Invalidate reset token
        resetToken.setDeleted(true);
        tokenRepository.save(resetToken);
        
        log.info("Password reset successfully for user: {}", user.getEmail());
    }
}
