package com.example.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    private String token;
    private String name;
    private String email;
    private String rollNumber;
    private String branch;
    private Integer semester;
    private String role;

}