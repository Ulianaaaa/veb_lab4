package com.lab4.backend4.dto;

import lombok.Data;
import jakarta.validation.constraints.*; // для валидации

@Data
public class PointRequest {

    @NotNull
    private Double x;

    @NotNull
    @Min(-5) @Max(5)
    private Double y;

    @NotNull
    @Positive
    private Double r;
}