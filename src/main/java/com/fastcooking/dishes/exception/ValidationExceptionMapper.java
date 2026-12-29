package com.fastcooking.dishes.exception;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException>{

	@Override
	public Response toResponse(ConstraintViolationException exception) {
		
        Map<String, String> errors = new HashMap<>();

        for (ConstraintViolation<?> v : exception.getConstraintViolations()) {
            
            String path = v.getPropertyPath().toString();
            String field = path.substring(path.lastIndexOf('.') + 1);
            
            errors.put(field, v.getMessage());
        }


        return Response
            .status(Status.BAD_REQUEST)
            .entity(Map.of("errosr", errors))
            .build();

	}

    
    
}
