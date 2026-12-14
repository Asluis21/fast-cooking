package com.fastcooking.dishes.entity;

public enum Region {
    COSTA,SIERRA,SELVA;
    
    @Override
    public String toString(){
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}