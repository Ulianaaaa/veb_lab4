package com.lab4.backend4.repository;

import com.lab4.backend4.model.Point;
import com.lab4.backend4.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointRepository extends JpaRepository<Point, Long> {

    List<Point> findAllByUser(User user);
    //это Derived Query Method (Метод, выведенный из названия) идея в том что я не пишу sql
    //просто называю метод по-английски, а Spring переводит это в SQL и разбирает названме метод по частям
    //find -SELECT
    //All-возвращаем весь список (List)
    //By - условие WHERE
    //User -нужно искать по полю user к-ое объявили в сущности Point
    //те Spring сам генерирует и выполняет такой SQL: SELECT * FROM points WHERE user_id = ?
    //и вместо вопроса он подставит ID того пользователя, к-ое передашь в метод
}