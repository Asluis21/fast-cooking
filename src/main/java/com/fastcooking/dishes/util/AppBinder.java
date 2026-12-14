package com.fastcooking.dishes.util;

import javax.sql.DataSource;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

import com.fastcooking.dishes.repository.DishRepository;
import com.fastcooking.dishes.repository.JdbcDishRepository;
import com.fastcooking.dishes.service.DishService;
import com.fastcooking.dishes.service.DishServiceImpl;

import jakarta.inject.Singleton;

public class AppBinder extends AbstractBinder{

    
    @Override
    protected void configure() {
        
        bind(Database.create()).to(DataSource.class);
        bind(JdbcDishRepository.class).to(DishRepository.class).in(Singleton.class);
        bind(DishServiceImpl.class).to(DishService.class).in(Singleton.class);
    }
}
