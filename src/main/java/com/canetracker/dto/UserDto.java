package com.canetracker.dto;

import lombok.Data;

//Add your annotations here
@Data
public class UserDto {
    private String email;
    private String fullName;
    private String password;
    private String role;
    private String active;
}
