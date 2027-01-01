package com.fastcooking.dishes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.dto.PageResponse;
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
            
            id = ++lastId; 

            dishes.put(id, new Dish(
                id,
                "Papa a la huancaina", 
                "Papa herbida acompañada con una crema a base de leche y aji amarillo", 
                Region.COSTA, 
                40
            ));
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
        public List<Dish> findAll(int page, int size) {
            
            return dishes
                .values()
                .stream()
                .sorted(Comparator.comparing(Dish::getId))
                .skip(size * page)
                .limit(size)
                .toList();
        }

        @Override
        public List<Dish> findByRegion(Region region, int page, int size) {
            return dishes
                .values()
                .stream()
                .sorted(Comparator.comparing(Dish::getId))
                .filter(d -> d.getRegion() == region)
                .skip(size * page)
                .limit(size)
                .toList();
        }

        @Override
        public long count() {
            return dishes
                .values()
                .size();

        }

        @Override
        public long countByRegion(Region region) {
            return dishes
                .values()
                .stream()
                .filter(d -> d.getRegion() == region)
                .count();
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
    void findAllWithPaginationReturnSelectedDishes(){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        PageResponse<DishResponse> dishes = dishService.findAll(0,2);
        PageResponse<DishResponse> secondDishPage = dishService.findAll(1,2);

        assertEquals(2, dishes.content().size());
        assertEquals(2, dishes.content().get(1).id());
        assertEquals(1, secondDishPage.content().size());
        
        // Pages
        assertEquals(3, dishes.totalElements());
        assertEquals(2, dishes.totalPages());
    }
    
    @Test
    void findByRegionWithPaginationReturnSelectedDishes(){
        
        DishService dishService = new DishServiceImpl(new InMemoryDishRepository());

        PageResponse<DishResponse> dishes = dishService.findByRegion(Region.COSTA,0,2);
        PageResponse<DishResponse> secondDishPage = dishService.findByRegion(Region.COSTA,1,2);

        assertEquals(2, dishes.content().size());
        assertEquals(3, dishes.content().get(1).id());
        assertEquals(0, secondDishPage.content().size());

        // Pages
        assertEquals(2, dishes.totalElements());
        assertEquals(1, dishes.totalPages());
    }

    
}
