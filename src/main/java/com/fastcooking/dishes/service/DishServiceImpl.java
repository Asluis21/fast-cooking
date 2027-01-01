package com.fastcooking.dishes.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.dto.PageResponse;
import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;
import com.fastcooking.dishes.mapper.DishMapper;
import com.fastcooking.dishes.repository.DishRepository;

import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

public class DishServiceImpl implements DishService{

    private DishRepository dishRepository;

    @Inject
    public DishServiceImpl(DishRepository dishRepository) {
        this.dishRepository = dishRepository;
    }

    @Override
    public DishResponse create(DishRequest request) {
        Dish saved = dishRepository.save(DishMapper.toEntity(request));
        return DishMapper.toResponse(saved);
    }

    @Override
    public DishResponse update(Long id, DishRequest request) {
        try {
            Dish saved = dishRepository.save(DishMapper.toEntity(id, request));
            return DishMapper.toResponse(saved);
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage());   // Jersey turns this into HTTP 404
        }
    }

    @Override
    public void delete(Long id) {
        if(!dishRepository.deleteById(id)) {
            throw new NotFoundException("Dish " + id + " not found");
        }
    }

    @Override
    public DishResponse findById(Long id) {
        
        Optional<Dish> dishOptional = dishRepository.findById(id);

        if(dishOptional.isPresent()){
            return DishMapper.toResponse(dishOptional.get());
        }

        throw new NotFoundException("Dish " + id + " not found");
    }

    @Override
    public PageResponse<DishResponse> findAll(int page, int size) {
        
        List<DishResponse> dishResponses = dishRepository
            .findAll(page, size)
            .stream()
            .map(DishMapper::toResponse)
            .toList();

        long totalDishes = dishRepository.count();
        long totalPages = (totalDishes + size - 1) / size;

        return new PageResponse<DishResponse>(dishResponses, page, size, totalDishes, totalPages);
    }

    @Override
    public PageResponse<DishResponse> findByRegion(Region region, int page, int size) {
        
        List<DishResponse> dishResponses = dishRepository
            .findByRegion(region, page, size)
            .stream()
            .map(DishMapper::toResponse)
            .toList();

        long totalDishes = dishRepository.countByRegion(region);
        long totalPages = (totalDishes + size - 1) / size;

        return new PageResponse<DishResponse>(dishResponses, page, size, totalDishes, totalPages);
    }
}
