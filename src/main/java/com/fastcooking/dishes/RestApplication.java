package com.fastcooking.dishes;

import java.io.IOException;
import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import com.fastcooking.dishes.exception.ValidationExceptionMapper;
import com.fastcooking.dishes.exception.ValidationRegionExceptionMapper;
import com.fastcooking.dishes.filter.CorsFilter;
import com.fastcooking.dishes.resource.DishResource;
import com.fastcooking.dishes.util.AppBinder;
import com.fastcooking.dishes.util.ObjectMapperImpl;


public class RestApplication {

    private final static String URL = "http://localhost:8080";

    public static void main(String[] args) throws IOException {
        
        ResourceConfig resourceConfig = new ResourceConfig();

        resourceConfig
            .register(DishResource.class)
            .register(JacksonFeature.class)
            .register(CorsFilter.class)
            .register(new AppBinder())
            .register(new ObjectMapperImpl())
            .register(ValidationExceptionMapper.class)
            .register(ValidationRegionExceptionMapper.class);


        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(URL), resourceConfig);

        System.out.println("Running....");
        
        System.in.read();   

        server.shutdownNow();

        System.out.println("Server stopped.");
    }
}