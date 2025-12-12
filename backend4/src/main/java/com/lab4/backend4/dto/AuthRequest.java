package com.lab4.backend4.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}