package com.fastcooking.dishes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;
import com.fastcooking.dishes.repository.DishRepository;

import jakarta.ws.rs.NotFoundException;

class DishServiceImplTest {

    class InMemoryDishRepository implements DishRepository {

        Map<Long, Dish> dishes = new HashMap<>();
        private long lastId = 0;

        InMemoryDishRepository(){

            long id = ++lastId;

            dishes.put(id, new Dish(
                id,
                "ceviche", 
                "pescado marinado con limon", 
                Region.COSTA, 
                30
            ));

            id = ++lastId;
            
            dishes.put(id, new Dish(
                id,
                "Pachamanca", 
                "Turbeculos y carnes enterrados con hiervas y cuviertos de piedras", 
                Region.SIERRA, 
                480
            ));
        }

		@Override
		public List<Dish> findAll() {
			// TODO Auto-generated method stub
			throw new UnsupportedOperationException("Unimplemented method 'findAll'");
		}

		@Override
		public Optional<Dish> findById(Long id) {
            
            return Optional.ofNullable(dishes.get(id));
		}

		@Override
		public Dish save(Dish dish) {

            if(dish.getId() != null && !dishes.containsKey(dish.getId())) throw new NoSuchElementException();

            Long nextId = dish.getId() == null ? ++lastId : dish.getId();
            
            Dish newDish = new Dish( 
                nextId,
                dish.getName(),
                dish.getDescription(),
                dish.getRegion(),
                dish.getPreparationTimeMinutes()
            );

            dishes.put(nextId, newDish);

            return newDish;
		}

		@Override
		public boolean deleteById(Long id) {
			Dish removedDish = dishes.remove(id);

            return removedDish != null;
		}

		@Override
		public List<Dish> findByRegion(Region region) {
			
            return dishes
                .values()
                .stream()
                .filter(d -> d.getRegion() == region)
                .toList();
		}

    }

    @Test
    void findByIdReturnsADish(){

        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        DishResponse dishFound = dishService.findById(1L);

        assertEquals(Long.valueOf(1L), dishFound.id());
        assertEquals("ceviche", dishFound.name());
        assertEquals("pescado marinado con limon", dishFound.description());
        assertEquals(Region.COSTA, dishFound.region());
        assertEquals(Integer.valueOf(30), dishFound.preparationTimeMinutes());

    }
    
    @Test
    void findByIdThrowsNotFoundWhenMissing (){

        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        NotFoundException notFoundExceptionResult = assertThrows(NotFoundException.class, 
            () -> dishService.findById(99L));

        assertEquals("Dish 99 not found", notFoundExceptionResult.getMessage());
    }

    @Test
    void createReturnsDishWithNewId(){

        InMemoryDishRepository repository = new InMemoryDishRepository();
        DishService dishService = new DishServiceImpl(repository);
        
        DishRequest newDish = new DishRequest(
            "arroz con pollo", 
            "arroz con salsa verde y pollo frito", 
            Region.COSTA, 
            60
        );

        DishResponse savedDish = dishService.create(newDish);

        assertEquals(repository.lastId, savedDish.id());
        assertEquals("arroz con pollo", savedDish.name());
        assertEquals("arroz con salsa verde y pollo frito", savedDish.description());
        assertEquals(Region.COSTA, savedDish.region());
        assertEquals(Integer.valueOf(60), savedDish.preparationTimeMinutes());
    }

    @Test
    void updateThrowsNotFoundWhenMissing (){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        DishRequest updateDish = new DishRequest(
            "arroz con pollo", 
            "arroz con salsa verde y pollo frito", 
            Region.COSTA, 
            60
        );

        assertThrows(NotFoundException.class, () -> {
            dishService.update(99L, updateDish);
        });
    }
    
    @Test
    void updateDishChangeValues (){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        DishRequest updateDish = new DishRequest(
            "ceviche", 
            "Pescado crudo con limon y condimentos", 
            Region.COSTA, 
            10
        );

        DishResponse dishResponse = dishService.update(1L, updateDish);
        
        assertEquals(Long.valueOf(1L), dishResponse.id());
        assertEquals(updateDish.name(), dishResponse.name());
        assertEquals(updateDish.description(), dishResponse.description());
        assertEquals(updateDish.region(), dishResponse.region());
        assertEquals(updateDish.preparationTimeMinutes(), dishResponse.preparationTimeMinutes());

    }

    @Test
    void deleteThrowsNotFoundWhenMissing (){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        assertThrows(NotFoundException.class, () -> {
            dishService.delete(99L);
        });
    }
    
    @Test
    void deleteRemovesTheDish (){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        dishService.delete(1L);
        
        NotFoundException notFoundExceptionResult = assertThrows(NotFoundException.class, 
            () -> dishService.findById(1L));

        assertEquals("Dish 1 not found", notFoundExceptionResult.getMessage());

    }

    @Test
    void findByRegionReturnFilteredDishes(){

        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        List<DishResponse> dishes = dishService.findByRegion(Region.SIERRA);

        assertEquals(1, dishes.size());

        for (DishResponse dishResponse : dishes) {
            assertEquals(Region.SIERRA, dishResponse.region());
        }
    }
}
