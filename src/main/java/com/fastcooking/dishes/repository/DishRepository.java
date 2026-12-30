package com.fastcooking.dishes.repository;

import java.util.List;
import java.util.Optional;

import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;

public interface  DishRepository {
    
    List<Dish> findAll();
    Optional<Dish> findById(Long id);
    Dish save(Dish dish);      
    boolean deleteById(Long id);
    List<Dish> findByRegion(Region region);
}
