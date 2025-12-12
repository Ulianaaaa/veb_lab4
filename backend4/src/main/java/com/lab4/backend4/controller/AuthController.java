package com.lab4.backend4.controller;

import com.lab4.backend4.dto.AuthRequest;
import com.lab4.backend4.dto.JwtResponse;
import com.lab4.backend4.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
//принимает джсон с логином и паролем от ангуляра. чз этот класс ангуляр будет общаться с сервисом
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {
        //RequestBody ; ангуляр присылает джсон вида {'username':"uliana, "password":"123"} а спринг прревращает его в объект AuthRequest
        //ResponseEntity<?> - универсальный конверт для http ответа (там статус кода, тело и заголовки)
        try {
            authService.register(request); //пытаемся зарегестрировать
            return ResponseEntity.ok("Пользователь успешно зарегистрирован");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); //400 + текст ошибки
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            JwtResponse response = authService.login(request); //пытаемся войти
            return ResponseEntity.ok(response); //200 + json с токеном
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Неверный логин или пароль"); //401
        }
    }
}