package com.canetracker.service;

import com.canetracker.dto.UserDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface AuthService {
    ResponseEntity<String> signup(UserDto userDto);

    ResponseEntity<String> login(String email, String password);

    ResponseEntity<String> verifyEmail(String token);

    ResponseEntity<String> resendVerificationToken(String email);

    ResponseEntity<String> forgotPassword(String email);

    ResponseEntity<String> resetPassword(String token, String newPassword);

    ResponseEntity<String> changePassword(String email, String currentPassword, String newPassword);
}
