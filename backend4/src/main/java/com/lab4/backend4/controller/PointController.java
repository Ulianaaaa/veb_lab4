package com.lab4.backend4.controller;

import com.lab4.backend4.dto.PointRequest;
import com.lab4.backend4.model.Point;
import com.lab4.backend4.service.PointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController //класс отвечает за веб запросы. отвечает он не http страницами а json данными
@RequestMapping("/api/points") //все запросы начинающиеся с этого сюда направляеме
@RequiredArgsConstructor //создаем конструктор для поля pointService
public class PointController {

    private final PointService pointService; //подключили сервис

    @GetMapping //срабатывает когда ангуляр делает гет запос на api/points
    public List<Point> getAllPoints(Principal principal) { //тк spring security уже првоерил токени и положил его в principal
        //мы через Principal.getName получаем логин и отдаем список точек по этому юзеру. а спринг сам превратит джава список в json массив
        return pointService.getAllPoints(principal.getName());
    }

    @PostMapping//сработает на пост запросах
    public ResponseEntity<Point> addPoint(@RequestBody @Valid PointRequest request, Principal principal) {
        //RequestBody - береь json к-ый прислал ангуляр и преваращет его в дажва объект PointRequest, Valid - проверяет что занчения нормальные (те если У>5 - метод даже не начнеися)
        Point savedPoint = pointService.addPoint(request, principal.getName()); //вызываем сервис, что наддо приготовить эту точку для юзера, чью имя сейчас в паспорте
        return ResponseEntity.ok(savedPoint); //возвращаем статус 200 и слхраненную точку внутри
    }
}