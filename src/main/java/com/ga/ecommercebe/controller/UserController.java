package com.ga.ecommercebe.controller;


import com.ga.ecommercebe.dto.user.*;
import com.ga.ecommercebe.model.Token;
import com.ga.ecommercebe.model.User;
import com.ga.ecommercebe.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users") // localhost:7070/api/users/
@Slf4j
public class UserController {
    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto requestDto) {
        log.info("Login request for email: {}", requestDto.getEmail());
        Token token = userService.login(
                requestDto.getEmail(),
                requestDto.getPassword()
        );

        LoginResponseDto responseDto = new LoginResponseDto();
        responseDto.setTokenValue(token.getValue());
        log.info("Login successful for email: {}", requestDto.getEmail());
        return responseDto;
    }

    @PostMapping("/signup")
    public UserDto signUp(@RequestBody SignUpRequestDto requestDto) {
        log.info("SignUp request for email: {}", requestDto.getEmail());
        User user = userService.signUp(
                requestDto.getName(),
                requestDto.getEmail(),
                requestDto.getPassword()
        );
        log.info("SignUp successful for email: {}", requestDto.getEmail());
        //Convert User to UserDto
        return UserDto.from(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logOut(@RequestBody LogOutRequestDto requestDto) {
        log.info("Logout request for token: {}", requestDto.getTokenValue());
        userService.logOut(requestDto.getTokenValue());
        log.info("Logout successful for token: {}", requestDto.getTokenValue());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //localhost:8080/users/validate/token
    @GetMapping("/validate/{token}")
    public ResponseEntity<UserDto> validateToken(@PathVariable("token") String tokenValue) {
        log.info("Validating token: {}", tokenValue);
        User user = userService.validateToken(tokenValue);
        ResponseEntity<UserDto> responseEntity = null;
        if (user == null) {
            log.warn("Token validation failed for token: {}", tokenValue);
            responseEntity = new ResponseEntity<>(
                    null,
                    HttpStatus.UNAUTHORIZED
            );
        } else {
            log.info("Token validation successful for token: {}", tokenValue);
            responseEntity = new ResponseEntity<>(
                    UserDto.from(user),
                    HttpStatus.OK
            );
        }

        return responseEntity;
    }

    @PostMapping("/update-profile")
    public ResponseEntity<UserDto> updateProfile(
            @RequestHeader("Authorization") String token,
            @RequestBody UpdateProfileRequestDto requestDto) {
        log.info("Update profile request for token: {}", token);

        User user = validateTokenAndGetUser(token);
        if (user == null) {
            return new ResponseEntity<>(null, HttpStatus.UNAUTHORIZED);
        }

        User updatedUser = userService.updateProfile(user, requestDto);
        log.info("Profile updated successfully for user: {}", updatedUser.getEmail());

        return new ResponseEntity<>(UserDto.from(updatedUser), HttpStatus.OK);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getProfile(@RequestHeader("Authorization") String token) {
        log.info("Get profile request for token: {}", token);

        User user = validateTokenAndGetUser(token);
        if (user == null) {
            return new ResponseEntity<>(null, HttpStatus.UNAUTHORIZED);
        }

        return new ResponseEntity<>(UserDto.from(user), HttpStatus.OK);
    }

    @PostMapping("/request-password-reset")
    public ResponseEntity<String> requestPasswordReset(@RequestBody PasswordResetRequestDto requestDto) {
        log.info("Password reset request for email: {}", requestDto.getEmail());

        userService.requestPasswordReset(requestDto);

        return new ResponseEntity<>("Password reset email sent if email exists", HttpStatus.OK);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody PasswordResetConfirmDto requestDto) {
        log.info("Password reset confirmation");

        try {
            userService.resetPassword(requestDto);
            return new ResponseEntity<>("Password reset successfully", HttpStatus.OK);
        } catch (RuntimeException e) {
            log.error("Password reset failed", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    private User validateTokenAndGetUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String tokenValue = authHeader.substring(7);
        return userService.validateToken(tokenValue);
    }

    @GetMapping("/sample")
    public void sampleAPI() {
        log.info("Got a Sample API request.");
    }
}
