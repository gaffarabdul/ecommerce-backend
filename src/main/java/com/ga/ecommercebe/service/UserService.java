package com.ga.ecommercebe.service;


import com.ga.ecommercebe.dto.user.PasswordResetConfirmDto;
import com.ga.ecommercebe.dto.user.PasswordResetRequestDto;
import com.ga.ecommercebe.dto.user.UpdateProfileRequestDto;
import com.ga.ecommercebe.model.*;

public interface UserService {
    Token login(String email, String password);

    User signUp(String name, String email, String password);

    User validateToken(String tokenValue);

    void logOut(String tokenValue);
    
    User updateProfile(User user, UpdateProfileRequestDto request);
    
    void requestPasswordReset(PasswordResetRequestDto request);
    
    void resetPassword(PasswordResetConfirmDto request);
}
