package com.fastcooking.dishes.mapper;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.entity.Dish;

public final class DishMapper {

    private DishMapper() {
    }

    /** New dish from a request; the id is assigned by the database. */
    public static Dish toEntity(DishRequest request) {
        return toEntity(null, request);
    }

    /** Dish with a known id, e.g. for updates. */
    public static Dish toEntity(Long id, DishRequest request) {
        if (request == null) {
            return null;
        }
        return new Dish(
            id,
            request.name(),
            request.description(),
            request.region(),
            request.preparationTimeMinutes()
        );
    }

    public static DishResponse toResponse(Dish dish) {
        if (dish == null) {
            return null;
        }
        return new DishResponse(
            dish.getId(),
            dish.getName(),
            dish.getDescription(),
            dish.getRegion(),
            dish.getPreparationTimeMinutes()
        );
    }
}
