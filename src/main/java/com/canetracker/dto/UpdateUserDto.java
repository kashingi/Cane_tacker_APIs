package com.canetracker.dto;

import lombok.Data;

//Add your annotations here
@Data
public class UpdateUserDto {

    private String fullName;
    private String role;        // ADMIN, OWNER, USER
    private Boolean active;
}
