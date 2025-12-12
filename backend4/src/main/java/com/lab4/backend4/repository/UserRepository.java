package com.lab4.backend4.repository;

import com.lab4.backend4.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> { //JpaRepository предоставляет разыне методы
    // для работы с бд, типа .save(point) -сохранить в БД (INSERT/UPDATE) .findAll()- вернуть список всех записей (SELECT *)
    //.findById(id)-найти по ID .delete(point) .count()  и тд
    //а User и long - это значит что репохиторий будет работать с таблицей user, у к-ой первичный ключ(id) типа лонг
    Optional<User> findByUsername(String username);
    //аналогично те тоже метод генерируется из названия
    //find -SELECT
    //By -WHERE
    //Username -поле username
    //SELECT * FROM users WHERE username = 'uliana'
    //optional это типо коробка безопсности, нужен чтобы можно было без ошибок обработатть пустоту
}