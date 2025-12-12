package com.lab4.backend4.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity //это не класс а таблица в бд
@Table(name = "users")
@Data
//вместо того чтобы писать оч много кода, те getUsername(), setUsername(), getPassword(), toString(), equals(), hashCode() и тд, @Data и Lombok создает эти методы автомат во время компиляции
@NoArgsConstructor
//генерирует пустой конструктор (public User() {}) те для JPA Hibernate обязательно нужен пустой конструктор, чтоб он мог создать объект, когда достает данные из базы. без этой аннотации программа вроде упадет с ошибкой
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //@GeneratedValue не придумывает ID вручную те бд сама назначает следующий номер 1б 2б 3 и тд
    //IDENTITY-это стратегия для Postgres он использует тип SERIAL или BIGSERIAL еч т такое
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; //тут юудем хранить не сам пароль (типа 12345), а его хэш (зашифрованную наобр букв)

    public User(String username, String password) { //констурктуор для созланмя пользвоателе
        this.username = username;
        this.password = password;
    }
}

//те на выходе у мен ябудет че то типа такого запроса ну вроде(надо уточнить)
//CREATE TABLE users (
 //       id BIGSERIAL PRIMARY KEY,
 //       username VARCHAR(255) NOT NULL UNIQUE,
//password VARCHAR(255) NOT NULL
//);