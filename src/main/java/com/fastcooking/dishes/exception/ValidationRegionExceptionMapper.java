package com.fastcooking.dishes.exception;

import java.util.HashMap;
import java.util.Map;

import org.glassfish.jersey.server.ParamException;
import org.glassfish.jersey.server.ParamException.QueryParamException;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

public class ValidationRegionExceptionMapper implements  ExceptionMapper<ParamException.QueryParamException>{

	@Override
	public Response toResponse(QueryParamException exception) {
		
        Map<String, String> errors = new HashMap<>();

        String name = exception.getParameterName(); 
        String message = "region".equals(name)
                ? "must be one of COSTA, SIERRA, SELVA"
                : "invalid value";

        errors.put(name, message);

        return Response
            .status(Status.BAD_REQUEST)
            .entity(Map.of("errors", errors))
            .build();
	}
}
