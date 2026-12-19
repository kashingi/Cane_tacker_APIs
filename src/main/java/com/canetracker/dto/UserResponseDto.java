package com.canetracker.dto;

import lombok.Data;

import java.time.Instant;

//Add your annotations here
@Data
public class UserResponseDto {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private boolean active;
    private boolean emailVerified;
    private Instant createdAt;
}
