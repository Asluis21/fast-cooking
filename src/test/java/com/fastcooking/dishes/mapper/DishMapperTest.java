package com.fastcooking.dishes.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;

class DishMapperTest {

    
    @Test
    void toResponseCopiesAllFields(){
        
        Dish dish = 
            new Dish(
                1L,
                "ceviche", 
                "pescado marinado con limon", 
                Region.COSTA, 
                30
            );

        DishResponse dishResponse = DishMapper.toResponse(dish);

        assertEquals(Long.valueOf(1), dishResponse.id());
        assertEquals("ceviche", dishResponse.name());
        assertEquals("pescado marinado con limon", dishResponse.description());
        assertEquals(Region.COSTA, dishResponse.region());
        assertEquals(Integer.valueOf(30), dishResponse.preparationTimeMinutes());

    }

    @Test
    void toEntityWithoutIdLeavesIdNull(){

        DishRequest dishRequest = new DishRequest(
            "ceviche",
            "pescado marinado con limon",
            Region.COSTA,
            15);

        Dish dishEntity = DishMapper.toEntity(dishRequest);

        assertNull(dishEntity.getId());
        assertEquals("ceviche", dishEntity.getName());
        assertEquals("pescado marinado con limon", dishEntity.getDescription());
        assertEquals(Region.COSTA, dishEntity.getRegion());
        assertEquals(Integer.valueOf(15), dishEntity.getPreparationTimeMinutes());
    }

    @Test
    void toEntityWithIdKeepsthatId(){

        DishRequest dishRequest = new DishRequest(
            "ceviche",
            "pescado marinado con limon",
            Region.COSTA,
            15);

        Dish dishEntity = DishMapper.toEntity(1L, dishRequest);

        assertEquals(Long.valueOf(1L), dishEntity.getId());
        assertEquals("ceviche", dishEntity.getName());
        assertEquals("pescado marinado con limon", dishEntity.getDescription());
        assertEquals(Region.COSTA, dishEntity.getRegion());
        assertEquals(Integer.valueOf(15), dishEntity.getPreparationTimeMinutes());
    }
}
