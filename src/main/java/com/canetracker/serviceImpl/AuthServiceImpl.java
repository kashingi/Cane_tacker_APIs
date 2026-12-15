package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.UserDto;
import com.canetracker.entity.User;
import com.canetracker.repository.UserRepository;
import com.canetracker.security.JwtUtil;
import com.canetracker.service.AuthService;
import com.canetracker.utils.CaneTrackUtils;
import com.canetracker.utils.EmailUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

//Add your annotations here
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    //Autowire here
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailUtils emailUtils;
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    public ResponseEntity<String> signup(UserDto userDto) {
        try {
            if (userRepository.findByEmail(userDto.getEmail()).isPresent()) {
                return CaneTrackUtils.getResponseEntity("Email already exists", HttpStatus.BAD_REQUEST);
            }
            User user = new User();
            user.setFullName(userDto.getFullName());
            user.setEmail(userDto.getEmail());
            user.setRole("USER");
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            user.setActive(false);
            user.setEmailVerified(false);
            user.setCreatedAt(Instant.now());
            user.setUpdatedAt(Instant.now());

            String verificationToken = UUID.randomUUID().toString();
            user.setVerificationToken(verificationToken);
            user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));

            //Save user
            userRepository.save(user);

            //Send Email to the user
            emailUtils.sendVerificationEmail(user.getEmail(), verificationToken);

            return CaneTrackUtils.getResponseEntity("User created successfully", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> login(String email, String password) {
        try {
            log.info("Inside login function {}", email);
            Optional<User> optionalUser = userRepository.findByEmail(email);
            if (optionalUser.isEmpty() || !passwordEncoder.matches(password, optionalUser.get().getPassword())) {
                return CaneTrackUtils.getResponseEntity("Invalid email or password.", HttpStatus.UNAUTHORIZED);
            }
            User user = optionalUser.get();

            if (!user.isActive()) {
                return CaneTrackUtils.getResponseEntity("Your account has been deactivated. Please contact support for assistance", HttpStatus.BAD_REQUEST);
            }
            if (!user.isEmailVerified()) {
                return CaneTrackUtils.getResponseEntity("Please verify your email before logging in. Check your inbox for the verification link.", HttpStatus.UNAUTHORIZED);
            }
            final String token = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getFullName());


            return new ResponseEntity<String>("{\"token\":\"" + token + "\"}", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> verifyEmail(String token) {
        try {
            User user = userRepository.findByVerificationToken(token);

            if (user == null) {
                return CaneTrackUtils.getResponseEntity("Invalid or expired verification token.", HttpStatus.BAD_REQUEST);
            }

            if (user.getVerificationTokenExpiry() == null || user.getVerificationTokenExpiry().isBefore(Instant.now())) {
                return CaneTrackUtils.getResponseEntity("Verification token has expired, please request a new one", HttpStatus.BAD_REQUEST);
            }
            user.setEmailVerified(true);
            user.setActive(true);
            user.setVerificationToken(null);
            user.setVerificationTokenExpiry(null);

            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("Email verified successfully! You can now login", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> resendVerificationToken(String email) {
        try {
            Optional<User> optionalUser = userRepository.findByEmail(email);

            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            User user = optionalUser.get();
            String verificationToken = UUID.randomUUID().toString();

            user.setVerificationToken(verificationToken);
            user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));

            userRepository.save(user);

            emailUtils.sendVerificationEmail(email, verificationToken);

            return CaneTrackUtils.getResponseEntity("Verification token resent successfully, please check your email", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> forgotPassword(String email) {
        try {
            Optional<User> optionalUser = userRepository.findByEmail(email);

            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            User user = optionalUser.get();
            String verificationToken = UUID.randomUUID().toString();

            user.setVerificationToken(verificationToken);
            user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));

            userRepository.save(user);

            emailUtils.sendVerificationEmail(email, verificationToken);

            return CaneTrackUtils.getResponseEntity("Verification token resent successfully, please check your email", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> resetPassword(String token, String newPassword) {
        try {
            Optional<User> optionalUser = userRepository.findByPasswordResetToken(token);
            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Invalid or expired reset token", HttpStatus.BAD_REQUEST);
            }

            User user = optionalUser.get();
            if (user.getPasswordResetTokenExpiry() == null || user.getPasswordResetTokenExpiry().isBefore(Instant.now())) {
                return CaneTrackUtils.getResponseEntity("Reset token has expired", HttpStatus.BAD_REQUEST);
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            user.setPasswordResetToken(null);
            user.setPasswordResetTokenExpiry(null);

            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("Password reset successfully. You can now log in with your new password", HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<String> changePassword(String email, String currentPassword, String newPassword) {
        try {
            Optional <User> optionalUser = userRepository.findByEmail(email);
            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }
            User user = optionalUser.get();
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                return CaneTrackUtils.getResponseEntity("Current password is incorrect.", HttpStatus.BAD_REQUEST);
            }

            //Save the new credentials
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("Password changed successfully.", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
