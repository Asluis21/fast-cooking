package com.fastcooking.dishes.dto;

import com.fastcooking.dishes.entity.Region;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DishRequest(
    
    @NotBlank
    @Size(max = 100)
    String name,

    @Size(max = 500)
    String description,

    @NotNull
    Region region,

    @Positive
    @NotNull
    Integer preparationTimeMinutes
) {
    
}
