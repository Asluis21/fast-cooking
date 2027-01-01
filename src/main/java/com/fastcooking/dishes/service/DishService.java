package com.fastcooking.dishes.service;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.dto.PageResponse;
import com.fastcooking.dishes.entity.Region;

public interface DishService {
    
    DishResponse create (DishRequest request);
    DishResponse update (Long id, DishRequest request);
    void delete (Long id);
    DishResponse findById(Long id);
    PageResponse<DishResponse> findAll(int page, int size);
    PageResponse<DishResponse> findByRegion(Region region, int page, int size);

}
