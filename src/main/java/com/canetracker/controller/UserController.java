package com.canetracker.controller;

import com.canetracker.dto.UpdateUserDto;
import com.canetracker.dto.UserDto;
import com.canetracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping(path = "/v1/api/users")
public class UserController {

    private final UserService userService;


    @GetMapping("/getOwners")
    public ResponseEntity<?> getAssignableOwners() {

        return userService.getAssignableOwners();
    }

    //Add user
    @PostMapping(path = "/addUser")
    public ResponseEntity<String> addUser(@RequestBody UserDto userDto) {
        return userService.addUser(userDto);
    }

    /**
     * Get all users (ADMIN only)
     */
    @GetMapping(path = "/getAllUsers")
    public ResponseEntity<?> getAllUsers() {

        return userService.getAllUsers();
    }

    /**
     * Get single user by ID (ADMIN only)
     */
    @GetMapping("/getUserById/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    /**
     * Update user (ADMIN only)
     */
    @PutMapping("/updateUser/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UpdateUserDto userDto) {
        return userService.updateUser(id, userDto);
    }

    /**
     * Soft delete user (set active = false) - ADMIN only
     */
    @PutMapping("/deactivateUser/{id}")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {

        return userService.deactivateUser(id);
    }
}
