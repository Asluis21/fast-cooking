package com.fastcooking.dishes.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;

public class CorsFilter implements ContainerResponseFilter {

    private final Set<String> origins = 
        Arrays.stream(Dotenv.configure().ignoreIfMissing().load().get("CORS_ORIGINS", "http://localhost:5173").split(","))
        .map(String::trim)
        .filter(a ->  !a.isBlank())
        .collect(Collectors.toUnmodifiableSet());

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) throws IOException {
        
        String origin = req.getHeaderString("origin");

        if (origin != null && origins.contains(origin)) {

            res.getHeaders().add("Vary", "Origin");

            res.getHeaders().add("Access-Control-Allow-Origin", origin);
            
            // Allowed HTTP methods
            res.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
            
            // Allowed headers
            res.getHeaders().add("Access-Control-Allow-Headers", "Origin, Content-Type, Accept, Authorization");
                
        }

        
    }
    
}
