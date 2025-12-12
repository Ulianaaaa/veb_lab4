package com.lab4.backend4.service;

import com.lab4.backend4.dto.AuthRequest;
import com.lab4.backend4.dto.JwtResponse;
import com.lab4.backend4.model.User;
import com.lab4.backend4.repository.UserRepository;
import com.lab4.backend4.security.JwtCore;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
//получает логин и пароль и занимается шифрацией паролей, проверкой и выдачей токенов
@Service //бизнес логика
@RequiredArgsConstructor //конструктор для внедрения зависимостей
public class AuthService {

    private final UserRepository userRepository; //чтобы сохранять новых юзеров и проверять не занят ли логин
    private final PasswordEncoder passwordEncoder; // из SecurityConfig чтобы шифровать парольь
    private final AuthenticationManager authenticationManager; //  из SecurityConfig проверка на правильность логина и пароя
    private final JwtCore jwtCore; //печать для токеноа

    //  регистрация
    public void register(AuthRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) { //чекаем в бд если findByUsername верну что-то (isPresent) - значит логин занят - бросаем ошибку
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        User user = new User(); //создаем новый юз
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); //перед сохранением шифруем пароль
        userRepository.save(user); //сохраняем в бд(т е INSERT в таблицу user)
    }

    // вход
    public JwtResponse login(AuthRequest request) {
        // просим Spring Security проверить логин и пароль
        Authentication authentication = authenticationManager.authenticate( //authenticationManager берет логин и пароль и вызывает UserDetailServiceImpl, достает хэш
                //из базы и сверяет его с введенным паролем
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // если все ок, кладем пользователя в контекстБ теперь запрос считается авторизованным
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //генерируем токен
        String jwt = jwtCore.generateToken(authentication);//мы отдаем данные юзера в jwtCore и он возвраает доинеую строку

        // отдаем токен в обертке счтобы ангуляр получил объект типа {"token": "hgchg..."}
        return new JwtResponse(jwt);
    }
}