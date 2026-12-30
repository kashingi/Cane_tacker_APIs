package com.canetracker.service;

import com.canetracker.dto.UpdateUserDto;
import com.canetracker.dto.UserDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface UserService {
    ResponseEntity<?> getAssignableOwners();

    ResponseEntity<?> getAllUsers();

    ResponseEntity<?> getUserById(Long id);

    ResponseEntity<?> updateUser(Long id, UpdateUserDto userDto);

    ResponseEntity<?> deactivateUser(Long id);

    ResponseEntity<String> addUser(UserDto userDto);
}
