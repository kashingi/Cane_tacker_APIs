package com.canetracker.service;

import com.canetracker.dto.UpdateUserDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface UserService {
    ResponseEntity<?> getAssignableOwners();

    ResponseEntity<?> getAllUsers();

    ResponseEntity<?> getUserById(Long id);

    ResponseEntity<?> updateUser(Long id, UpdateUserDto userDto);

    ResponseEntity<?> deactivateUser(Long id);
}
