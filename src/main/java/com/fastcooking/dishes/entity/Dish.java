package com.fastcooking.dishes.entity;

public class Dish {
    
    private final Long id;
    private final String name;
    private final String description;
    private final Region region;
    private final Integer preparationTimeMinutes ;

    public Dish(Long id, String name, String description, Region region, Integer preparationTimeMinutes ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.region = region;
        this.preparationTimeMinutes  = preparationTimeMinutes ;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Region getRegion() {
        return region;
    }
    public Integer getPreparationTimeMinutes () {
        return preparationTimeMinutes;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Dish other = (Dish) obj;
        if (id == null) {
            if (other.id != null)
                return false;
        } else if (!id.equals(other.id))
            return false;
        return true;
    }
 
    
}
