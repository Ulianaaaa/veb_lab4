package com.lab4.backend4.service;

import org.springframework.stereotype.Service;

@Service // класс с бизнес-логикой
public class AreaCheckService {

    public boolean check(double x, double y, double r) {
        boolean inRectangle = (x >= 0 && x <= r && y <= 0 && y >= -r);
        boolean inTriangle = (x <= 0 && y <= 0 && y >= -x - r/2.0);
        boolean inCircle = (x <= 0 && y >= 0 && (x * x + y * y <= (r/2.0) * (r/2.0)));

        return inRectangle || inTriangle || inCircle;
    }
}