package com.lab4.backend4.security;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component//управляемый спрингом
@RequiredArgsConstructor //ломбок генерит конструктор для полей final
public class TokenFilter extends OncePerRequestFilter { //OncePerRequestFilter гарантирует что фильтр сработат 1 раз для одного запроса

    private final JwtCore jwtCore;//подключаем два инструмента: JwtCore - сканер чтобы читаиьт и прверчть токены
    private final UserDetailsService userDetailsService; //этот чтобы загружать данные из бд

    @Override //метод автоматич вызывается при каждом запросе(те когда кнопку нажимаешь)
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String jwt = null;
        String username = null;
        UserDetails userDetails = null;
        UsernamePasswordAuthenticationToken auth = null;

        try {
            // токен передается в заголовке с именем Authorization пытаюмь  достать токен из заголовка "Authorization"
            String headerAuth = request.getHeader("Authorization");

            if (headerAuth != null && headerAuth.startsWith("Bearer ")) { //проверяем есть ли вообще заголовок и стандарт требует,
                // чтобы перед токеном стояло слово приставка Bearer
                jwt = headerAuth.substring(7); // отрезаем Bearer (7 символов), оставляем только токен
            }

            if (jwt != null) {//если токен нашли
                try {
                    username = jwtCore.getNameFromJwt(jwt);//пытаемся достать username, получается в этот момент внутри метода
                    // getNameFromJwt происходит каши и срок годности
                } catch (ExpiredJwtException e) {
                    // если токен просрочен- ничего не делаем, аутентификация не пройдет
                }

                //если имя получили и пользователь еще не зашел в систему (getAuthentication() == null), тот
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    userDetails = userDetailsService.loadUserByUsername(username); // через UserDetailsService идем в бд и достаем
                    // полную информацию о пользователе-его ID, реальный пароль, права

                    //создаем объект аутентификации и кладем его в контекст
                    //UsernamePasswordAuthenticationToken- объект спринга, к-ый означает , что человек прошел проверку
                    //туда кладется: userDetails (Кто это), null (Пароль), getAuthorities()(права доступа)
                    auth = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

                    SecurityContextHolder.getContext().setAuthentication(auth);//это как фиксация входа
                    //как только мы записали в SecurityContextHolder объект auth, Spring Security считает, что для этого запроса
                    // пользователь авторизован" и теперь он сможет пройти в контроллер
                }
            }
        } catch (Exception e) {
        }

        filterChain.doFilter(request, response);//передали следующему фильтру
    }
}