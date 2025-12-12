package com.lab4.backend4.security;

import com.lab4.backend4.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;
//класс с правилами кого пускать, кого нет, как шифровать пароли как общаться с ангуляром итд
@Configuration //аннотация о то что внутри класс лежат настрйки , прочитай их при запуске
@EnableWebSecurity //включачет систему безопасности
@RequiredArgsConstructor //Lombok создает конструктор, чтобы внедрить зависимости userDetailsServiceImpl и tokenFilter
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final TokenFilter tokenFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); //алгоритм шифрования
        //этот бин нужен, чтобы при регистрации превращать пароль в хэш, а при входе сверять введенный пароль с хэшем из бд
    }

    //для управления аутентификацией (нужен для входа), те  используем его в Контроллере входа AuthController, будет проверятьчя логин и пароль юзера
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // основная цепочка правил безопасности
    @Bean
    @Primary
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) //CSRF (Cross-Site Request Forgery) -защита от подделки запросов с других сайтов
      // Для REST API она мешает поэтому отключаем (disable)
                .cors(cors -> cors.configurationSource(request -> {
                    var corsConfiguration = new CorsConfiguration();
                    corsConfiguration.setAllowedOriginPatterns(List.of("*")); // Разрешаем всем (или укажи "http://localhost:4200")
                    corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    corsConfiguration.setAllowedHeaders(List.of("*"));
                    corsConfiguration.setAllowCredentials(true);
                    return corsConfiguration;
                })) //CORS-правила общения между портами. по умол браузер запретит сайту на порту 4200 Angular делать запросы
                // на 8080 Java поэтому мы разрешаем запросы откуда угодно (*), любые методы (GET, POST), любые заголовки

                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.getWriter().write("Unauthorized.");
                        })   // обработка ошибок (если 401 то просто вернем статус, без редиректа)
                        //по умолч, если ты не залогинен, спринг пытается перенаправить на /login но для ангуляра это не нужно
                        // нужно чтобы сервер просто ответил кодом ошибки 401 Unauthorized
                )

                // отключаем сессии -у JWT, сервер не запоминает клиентов
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //по ум спринг создает JSESSIONID (cookie) и помнит пользователя а надо stateless

                // правила доступа
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll() //разрешить всеп доступ к адресам, начинающимся с /api/auth/ Разрешаем вход и регистрацию всем
                        .requestMatchers("/api/test/**").permitAll() // для тестов
                        .anyRequest().authenticated() //а любой другой запрос (к точкам условно)разрешть только если юзер авторизован
                )

                // всьавляем tokenfilter перед стандартным фильтром логина
                .addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();//собираем в готовый объект и передаем спрингу
    }
}