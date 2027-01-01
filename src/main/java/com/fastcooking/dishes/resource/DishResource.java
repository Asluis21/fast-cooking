package com.fastcooking.dishes.resource;

import java.net.URI;

import com.fastcooking.dishes.dto.DishRequest;
import com.fastcooking.dishes.dto.DishResponse;
import com.fastcooking.dishes.dto.PageResponse;
import com.fastcooking.dishes.entity.Region;
import com.fastcooking.dishes.service.DishService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

@Path("/dishes")
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
@Consumes(MediaType.APPLICATION_JSON + ";charset=UTF-8")
public class DishResource {
    
    private final DishService dishService;

    @Inject
    public DishResource(DishService dishService) {
        this.dishService = dishService;
    }

    @GET
    public PageResponse<DishResponse> findAll(
            @QueryParam("region") Region region, 
            @QueryParam("page") @DefaultValue("0") @Min(0) int page, 
            @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size
    ){

        if (region != null) {
            return  dishService.findByRegion(region, page, size);
        }
        
        return dishService.findAll(page, size);
    }

    @GET 
    @Path ("/{id}")
    public DishResponse findById(@PathParam("id") Long id){
        return dishService.findById(id);
    }

    @POST 
    public Response create(@Valid @NotNull DishRequest request, @Context UriInfo uriInfo){
        
        DishResponse dishCreated = dishService.create(request);

        UriBuilder builder =  uriInfo.getAbsolutePathBuilder();
        builder.path(dishCreated.id().toString());
        URI location = builder.build();
        
        return Response
            .created(location)
            .entity(dishCreated)
            .build();
        
    }

    @PUT 
    @Path ("/{id}")
    public Response update(@PathParam("id") Long id, @Valid @NotNull DishRequest request){
        
        DishResponse dishUpdated = dishService.update(id, request);

        return Response.ok(dishUpdated).build();
    }

    @DELETE 
    @Path ("/{id}")
    public void delete(@PathParam ("id") Long id){
        dishService.delete(id);
    }
}
