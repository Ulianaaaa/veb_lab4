package com.lab4.backend4.service;

import com.lab4.backend4.dto.PointRequest;
import com.lab4.backend4.model.Point;
import com.lab4.backend4.model.User;
import com.lab4.backend4.repository.PointRepository;
import com.lab4.backend4.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
//здесь получаем данные , делеам математику, временнные замеры и сохранение в бд
@Service // бизнес логика
@RequiredArgsConstructor //конструктор для внедрения зависимости
public class PointService {

    private final PointRepository pointRepository; //доступ к таблице точек
    private final UserRepository userRepository; //кк юзерам
    private final AreaCheckService areaCheckService; // к математике

    // добавление точки
    public Point addPoint(PointRequest request, String username) {
        long startTime = System.nanoTime(); //засекаем время для начала

        boolean isHit = areaCheckService.check(request.getX(), request.getY(), request.getR());//проверяем попадание, те мы передаем
        //координаты в areaCheckService и получаем тру или фолс

        User user = userRepository.findByUsername(username) //находим юзера по имене в бд
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username)); //если нет - кидаем ошибку

        // создаем сущность
        Point point = new Point();
        point.setX(request.getX());
        point.setY(request.getY());
        point.setR(request.getR());
        point.setHit(isHit);
        point.setCheckedTime(LocalDateTime.now()); //текущее впемя проверке
        point.setUser(user); //привязываем к владельцу

        long endTime = System.nanoTime();
        point.setExecutionTime(endTime - startTime);//скок работал код

        return pointRepository.save(point);//сохраняем точку в бд
    }

    // получение всех точек
    public List<Point> getAllPoints(String username) {//сначала находим юзера по имени и потом просим вернуть все точки гле
        //user_id равен id этого юзера
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return pointRepository.findAllByUser(user);
    }
}