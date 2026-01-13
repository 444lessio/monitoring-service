package com.beanhub.monitoring.controller;

import java.util.List;

import com.beanhub.monitoring.entity.Distributor;
import com.beanhub.monitoring.repository.DistributorRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/sync")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SyncController {

    @Inject
    private DistributorRepository repository;

    
    @POST
    public Response syncDistributor(Distributor distributor) {
       
        Distributor existing = repository.findById(distributor.getId());
        
        if (existing != null) {
            
            existing.setStatus(distributor.getStatus());
            existing.setCity(distributor.getCity());
            existing.setLat(distributor.getLat());
            existing.setLon(distributor.getLon());
            existing.setCurrentCredit(distributor.getCurrentCredit());
            
            
            repository.update(existing);
            System.out.println("Updated distributor: " + existing.getId());
        } else {
            // Crea nuovo
            repository.save(distributor);
            System.out.println("Created new distributor: " + distributor.getId());
        }
        
        return Response.ok("Synchronized").build();
    }


    @DELETE
    @Path("/{id}")
    public Response deleteDistributor(@PathParam("id") String id) { 
        System.out.println("Deletion request for: " + id);
        repository.deleteById(id);
        return Response.ok("Deleted").build();
    }

    
    @GET
    @Path("/{id}")
    public Response getDistributor(@PathParam("id") String id) { 
        Distributor d = repository.findById(id);
        if (d != null) {
            return Response.ok(d).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/export/xml")
    @Produces(MediaType.APPLICATION_XML) 
    public List<Distributor> getXmlData() {
        return repository.findAll();
    }
}