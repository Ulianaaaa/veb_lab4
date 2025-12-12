package com.lab4.backend4.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component //создается класс в единственном экземпляре и хранится в памяти
public class JwtCore { //этот класс создает токен и проверяет их на подлиннность

    @Value("${lab4.app.jwtSecret:MoiSuperSecretniyKlucDlyaLab4KotoriyDolzhenBytOchenDlinnym}")
    //@value("$lab4.app.jwtSecret) - он ищет эту настройку в проперцах , а после двоеточия идет значение по умолч
    //те если в файел настрек ничего нет - он исползует эту длинную строку. это тип секретный ключ для подписывания токенов
    //с его помощью можно заходить под именем админа
    private String jwtSecret;

    // время жизни токена 24 часа = 86400000 мс, те через сутки пользватель должен будет залогиниться заново
    @Value("${lab4.app.jwtExpirationMs:86400000}")
    private int jwtExpirationMs;

    //метод генерации токена, будет вызван после успешного ввода логина и пароля
    public String generateToken(Authentication authentication) { //Authentication - параметр входной, содержит всю инфу
        //о челе, к-ый прямо сейчас залогинился
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal(); //authentication.getPrincipal() - возвращает
        //общий объект Главный, те это UserDetailsImpl


        return Jwts.builder() //cтроим Jwts токен. он из 3 частей состоит: заголовок, данные, подпись
                .setSubject((userPrincipal.getUsername())) // зашиваем логин пользователя
                .setIssuedAt(new Date()) // берется текузее время сервера и записываем в поле iat , чтоб знать когда выдан токен
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs)) // когда токен отрубится
                .signWith(key(), SignatureAlgorithm.HS256) //подписываем секретным ключом
                //по сути берем имя и даты выше и смешиваем с ключом, а HS256 - алгоритм хэширования
                //вроде как создается каша на основе данных и ключа и если украдут токен и изменят имя, а секретного ключа
                //у него нет, то каша не будет совпадать с данными , сервер это увидит и выкинет токен
                .compact();//упаковка
    }

    //метод вытаскивания имени из токена, чтобы значть чей токен
    public String getNameFromJwt(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build()//создаем парсер, чтбы расшифровать. чз setSigningKey добавляем
                //в парсер ключ и билд говорит что парсер готов к работе
                .parseClaimsJws(token).getBody().getSubject(); //он проверяет кашу с шифр. строкой в джава объект Jws<Claims>
        //вытаскиваем тело, потом что там вся инфа и достаем поле subject (там логин)
    }

    //метод проверки токена на валидность, он запускается до того как мы начнем читатьь имя
    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(authToken);//пытаемся прочитать
            return true;
        } catch (Exception e) {
            // Если токен просрочен, подделан или некорректен или че то ошиька
            System.err.println("Invalid JWT token: " + e.getMessage());
        }
        return false;
    }

    // доп метод для кодирования ключа
    private Key key() {
        //берем строку jwtSecret , превращаем в байты и кодируем в BASE64 и создаем из этого объект ключа для алгоритма HMAC-sha
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(
                java.util.Base64.getEncoder().encodeToString(jwtSecret.getBytes())
        ));
    }
}