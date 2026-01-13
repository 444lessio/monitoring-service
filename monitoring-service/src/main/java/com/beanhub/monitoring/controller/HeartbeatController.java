package com.beanhub.monitoring.controller;

import com.beanhub.monitoring.repository.DistributorRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;

@Path("/monitoring")
public class HeartbeatController {

    @Inject
    private DistributorRepository repository;

    @POST
    @Path("/heartbeat/{id}")
    public Response sendHeartbeat(@PathParam("id") String id) {
        
        

        if (repository.findById(id) != null) {
            repository.updateHeartbeat(id);
            System.out.println("Heartbeat received for: " + id);
            return Response.ok("Heartbeat received for Distributor " + id).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity("Distributor " + id + " not found")
                           .build();
        }
    }
}