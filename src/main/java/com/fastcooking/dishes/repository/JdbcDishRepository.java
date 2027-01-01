package com.fastcooking.dishes.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import javax.sql.DataSource;

import com.fastcooking.dishes.entity.Dish;
import com.fastcooking.dishes.entity.Region;

import jakarta.inject.Inject;

public class JdbcDishRepository implements DishRepository{
    
    private final DataSource ds;

    @Inject
    public JdbcDishRepository(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public boolean deleteById(Long id) {

        String sql = "DELETE FROM dish WHERE id = ?";

        try (Connection c = ds.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setLong(1, id);
            int rowsDeleted = ps.executeUpdate();

            return rowsDeleted > 0;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting a dish", e);
        }
    }

    private Dish map(ResultSet rs) throws SQLException{
        return new Dish(rs.getLong("id"), 
            rs.getString("name"), 
            rs.getString("description"), 
            Region.valueOf(rs.getString("region")), 
            rs.getInt("preparation_time"));
    }

    @Override
    public Optional<Dish> findById(Long id) {
        
        String sql = "SELECT id, name, description, region, preparation_time FROM dish WHERE id = ?";

        try (Connection c = ds.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
                
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding the dish", e);
        }
    }

    @Override
    public Dish save(Dish dish) {

        String sql;
        boolean editMode = dish.getId() != null;
    
        if (editMode) {
            sql = """
                UPDATE dish 
                SET name = ?, description = ?, region = ?, preparation_time = ?
                WHERE id = ?
                """;
        }else{
            sql = "INSERT INTO dish(name, description, region, preparation_time) VALUES (?,?,?,?)";
        }
        

        try (Connection c = ds.getConnection();
            PreparedStatement ps = editMode ? c.prepareStatement(sql) : c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {

            ps.setString(1, dish.getName());
            ps.setString(2, dish.getDescription());
            ps.setString(3, dish.getRegion().name());
            ps.setInt(4, dish.getPreparationTimeMinutes());

            if (editMode) {
                ps.setLong(5, dish.getId());
            }

            int rowsUpdated = ps.executeUpdate();

            if(rowsUpdated == 0) {
                throw new NoSuchElementException("Dish " + dish.getId() +" not found");
            }
            
            if (editMode) {
                return dish;
            }

            

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if(rs.next()){
                    return new Dish(
                        rs.getLong("id"), 
                        dish.getName(), 
                        dish.getDescription(), 
                        dish.getRegion(), 
                        dish.getPreparationTimeMinutes());
                }

                throw new SQLException("No id returned");        
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving dish", e);
        }
    }

    @Override
    public List<Dish> findAll(int page, int size) {
        
        String sql = "SELECT id, name, description, region, preparation_time FROM dish ORDER BY id LIMIT ? OFFSET ?";

        try (
            Connection c = ds.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
        ) {

            ps.setInt(1, size);
            ps.setLong(2, (long) page * size);
            
            ResultSet rs = ps.executeQuery();
            
            List<Dish> dishs = new ArrayList<>();

            while (rs.next()) {
                dishs.add(map(rs));
            }

            return dishs;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding dishes", e);
        }
    }

    @Override
    public List<Dish> findByRegion(Region region, int page, int size) {
        String queryFindByRegion = "SELECT id, name, description, region, preparation_time FROM dish WHERE region = ? ORDER BY id LIMIT ? OFFSET ?";

        try (
            Connection c = ds.getConnection();
            PreparedStatement ps = c.prepareStatement(queryFindByRegion);
        ) {
            
            ps.setString(1, region.name());
            ps.setInt(2, size);

            ps.setLong(3, (long) page * size);

            ResultSet rs = ps.executeQuery();
            
            List<Dish> dishes = new ArrayList<>();
            while (rs.next()) {
                dishes.add(map(rs));
            }
            
            return dishes;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding dishes by region", e);
        }
    }

    @Override
    public long count() {

        String sql = "SELECT COUNT(*) FROM dish";

        try (
            Connection c = ds.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
        ) {
            
            try (ResultSet rs = ps.executeQuery();) {
    
                if (rs.next()) {
                    return rs.getLong(1);
                }
                
                throw new RuntimeException("There are not any results");

            }

        } catch (SQLException e) {
            throw new RuntimeException("Error counting dishes", e);
        }
    }

    @Override
    public long countByRegion(Region region) {
        
        String sql = "SELECT COUNT(*) FROM dish WHERE region = ?";
        
        try (
            Connection connection = ds.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
        ) {
            ps.setString(1, region.name());

            try (ResultSet rs = ps.executeQuery();) {
    
                if (rs.next()) {
                    return rs.getLong(1);
                }
                
                throw new RuntimeException("There are not any count by region: " + region.name());

            }

        } catch (SQLException e) {
            throw new RuntimeException("Error counting dishes with region: " + region.name(), e);
        }
    }

    
}
