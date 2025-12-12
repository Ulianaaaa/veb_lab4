package com.lab4.backend4.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
//генерирует параметризованный конструктор, к-ый принимает один параметр для каждого поля и инициализирует
// их с его помощью, тут создастся конструктор JwtResponse(String token)
public class JwtResponse {
    private String token;
}