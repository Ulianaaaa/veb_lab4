package com.lab4.backend4.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity //опять указание на бд таблицу, тут уже резульатиыт
@Table(name = "points")
@Data
@NoArgsConstructor
public class Point {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double x;
    private Double y;
    private Double r;
    private boolean hit;
    private LocalDateTime checkedTime;
    private long executionTime;

    @ManyToOne //много точек у одного пользрвателя
    @JoinColumn(name = "user_id", nullable = false)//cвязываем две таблицы по айди юзера
    //те spring создаст в таблице points дополнительную колонку с названием user_id и там будет храниться только число ID пользователя
    private User user;
}