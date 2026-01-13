package com.beanhub.monitoring.controller;

import com.beanhub.monitoring.entity.Distributor;
import com.beanhub.monitoring.repository.DistributorRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/machine")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MachineController {

    @Inject
    private DistributorRepository repository;

    
    @POST
    @Path("/{id}/login")
    public Response login(@PathParam("id") String id, Map<String, Object> payload) {
        Distributor d = repository.findById(id);
        
        if (d != null) {
            String userId = (String) payload.get("userId");
            

            Double credit = 0.0;
            if (payload.get("credit") instanceof Number) {
                credit = ((Number) payload.get("credit")).doubleValue();
            }

            d.setCurrentUser(userId); 
           
            d.setCurrentCredit(credit);
            
            repository.update(d); 
            
            System.out.println("LOGIN: User ID " + userId + " on " + id);
            return Response.ok(Map.of("message", "Successful connection")).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND).entity("Distributor not found").build();
    }

    
    @GET
    @Path("/{id}")
    public Response getStatus(@PathParam("id") String id) {
        Distributor d = repository.findById(id);
        
        if (d != null) {
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("machineId", d.getId());
            
            if (d.getCurrentUser() != null) {
                responseMap.put("userId", d.getCurrentUser());
                
               
                responseMap.put("userName", "User " + d.getCurrentUser()); 
                
                responseMap.put("credit", d.getCurrentCredit());
                responseMap.put("status", "BUSY");
            } else {
                responseMap.put("status", "AVAILABLE");
                responseMap.put("credit", 0.0);
            }

            return Response.ok(responseMap).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND).build();
    }
    
 
    @POST
    @Path("/{id}/logout")
    public Response logout(@PathParam("id") String id) {
        Distributor d = repository.findById(id);
        
        if (d != null) {
            d.setCurrentUser(null);
            
            d.setCurrentCredit(0.0);
            
            repository.update(d);
            
            System.out.println("LOGOUT: Distributor " + id + " Free.");
            return Response.ok(Map.of("message", "Disconnected")).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}