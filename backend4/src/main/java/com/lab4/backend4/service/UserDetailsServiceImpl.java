package com.lab4.backend4.service; // Лучше в service

import com.lab4.backend4.model.User;
import com.lab4.backend4.repository.UserRepository;
import com.lab4.backend4.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
//когда кто-то пытается войти на сайт спринг секьюрити не имеет прямого доступа к твоей бд , он не знает sql
//поэтому нужен этот класс и проверяет пришедший логин на наличие у себя в бд такой и если есть - отдает данные
@Service
public class UserDetailsServiceImpl implements UserDetailsService { //спринг секьюрити ищет в проекте любой класс к-ый реализует
    // этот интерфейс (UserDetailsService) и как только находит он поймет что чтобя найти пользователя, надо сюда обращаться

    @Autowired //забираем управление бд
    private UserRepository userRepository;//нам нажен UserRepository,тк только он умеет делать sql

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //мы возвращаем UserDetails понятный спрингу, в методе загружаем логин, чтобы найти пользователя
        //если не нашли, то бросаем исключение
        User user = userRepository.findByUsername(username) //тут делаем запрос в постгрес select * from users where username='uliana'
                //и вовращаем коробку optional<user>
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + username));
        //смотрим в коробку и если там есть User, мы его достаем и кладем в переменную user. и если коробка пустая - ошибка

        return UserDetailsImpl.build(user);//у нас есть user, но метод должен вернуть UserDetails. поэтому мы вызываем статич
        //метод build из класс-переходника userdetailimpl. он берет данные из user и упаковывает их в объект, к-ый принимает секбюрити
    }
}