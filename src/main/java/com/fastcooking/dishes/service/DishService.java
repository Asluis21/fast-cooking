package com.fastcooking.dishes.service;

import java.util.List;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.entity.Region;

public interface DishService {
    
    List<DishResponse> findAll();
    DishResponse create (DishRequest request);
    DishResponse update (Long id, DishRequest request);
    void delete (Long id);
    DishResponse findById(Long id);
    List<DishResponse> findByRegion(Region region);
}
