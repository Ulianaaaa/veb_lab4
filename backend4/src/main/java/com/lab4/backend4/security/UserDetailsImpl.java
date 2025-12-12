package com.lab4.backend4.security;

import com.lab4.backend4.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
//это класс переходик , тк спринг секюрити не знает про класс user. у него есть стандарт - интерфейс userdetails
//и мы берем юзера из базы и заворачиваем его в этот класс, проверяем что там все ок и отдаем спрингу
@Data
@AllArgsConstructor
public class UserDetailsImpl implements UserDetails { //implements UserDetails - класс будет вести себя как требуеь спринг секьюрити

    private Long id;
    private String username;
    private String password;

    // доп метод-сборщик- превращает нашего User в UserDetailsImpl
    public static UserDetailsImpl build(User user) {
        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getPassword()
        ); //по сути мы перекладываем даннные из user в UserDetailsImpl
    }

    @Override
    //метод пправа доступа
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList(); // у нас нет ролей (админ/юзер), поэтому возврващаем пустой список прав: прав нет, он обычный пользователь
    }

    //спринг секюрити перед тем как пустить юзера задает 4 вопроса
    @Override
    public boolean isAccountNonExpired() { return true; }//истек ли срок действия аккаунта? нет-акк вечный (true)
    @Override
    public boolean isAccountNonLocked() { return true; }//заблокирован ли аккаунт админом? нет (true)
    @Override
    public boolean isCredentialsNonExpired() { return true; }//истек ли срок действия пароля? нет - пар вечный (true)
    @Override
    public boolean isEnabled() { return true; }//активен ли аккаунт? да(true)
}