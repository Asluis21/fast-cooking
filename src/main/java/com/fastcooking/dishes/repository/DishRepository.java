package com.fastcooking.dishes.repository;

import java.util.List;
import java.util.Optional;

import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;

public interface  DishRepository {
    
    Optional<Dish> findById(Long id);
    Dish save(Dish dish);      
    boolean deleteById(Long id);
    List<Dish> findAll(int page, int size);
    List<Dish> findByRegion(Region region, int page, int size);
    long count();
    long countByRegion(Region region);
}
