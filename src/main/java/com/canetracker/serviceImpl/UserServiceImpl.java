package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.UpdateUserDto;
import com.canetracker.dto.UserDto;
import com.canetracker.dto.UserResponseDto;
import com.canetracker.entity.User;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.UserService;
import com.canetracker.utils.CaneTrackUtils;
import com.canetracker.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

//Add your annotations here
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;


    @Override
    public ResponseEntity<String> addUser(UserDto userDto) {
        try {
            if (userRepository.findByFullName(userDto.getFullName()).isPresent()) {
                return CaneTrackUtils.getResponseEntity("Name already exists", HttpStatus.BAD_REQUEST);
            }
            User user = new User();
            user.setFullName(userDto.getFullName());
            user.setRole("FIELD OFFICER");
            user.setActive(false);
            user.setCreatedAt(Instant.now());
            user.setUpdatedAt(Instant.now());

            //Save user
            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("User created successfully", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getAssignableOwners() {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            List<UserResponseDto> response = userRepository.findAssignableOwners()
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Assignable users retrieved successfully", response, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getAllUsers() {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            List<UserResponseDto> response = userRepository.findAllByRoleNotOrderByCreatedAtDesc("ADMIN")
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Users retrieved successfully", response, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getUserById(Long id) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            return CaneTrackUtils.getResponseEntity("User retrieved successfully", mapToDto(optionalUser.get()), HttpStatus.OK
            );
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> updateUser(Long id, UpdateUserDto userDto) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            User user = optionalUser.get();

            if (userDto.getFullName() != null && !userDto.getFullName().isBlank()) {
                user.setFullName(userDto.getFullName().trim());
            }

            if (userDto.getRole() != null && !userDto.getRole().isBlank()) {
                String role = userDto.getRole().trim().toUpperCase();
                if (!List.of("FIELD ATTENDANT", "FIELD OFFICER", "OFFICER").contains(role)) {
                    return CaneTrackUtils.getResponseEntity("Invalid role. Allowed: FIELD ATTENDANT, FIELD OFFICER, OFFICER", HttpStatus.BAD_REQUEST);
                }
                user.setRole(role);
            }

            if (userDto.getActive() != null) {
                user.setActive(userDto.getActive());
            }

            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("User updated successfully", mapToDto(user), HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> deactivateUser(Long id) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            User user = optionalUser.get();

            // Prevent deleting yourself
            if (user.getEmail() != null &&
                    user.getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser())) {
                return CaneTrackUtils.getResponseEntity("You cannot deactivate your own account", HttpStatus.BAD_REQUEST);
            }

            // Soft delete
            user.setActive(false);
            userRepository.save(user);

            return CaneTrackUtils.getResponseEntity("User deactivated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ========== MAPPER ==========
    private UserResponseDto mapToDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setEmailVerified(user.isEmailVerified());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
