package com.beanhub.monitoring.controller;

import com.beanhub.monitoring.entity.Distributor;
import com.beanhub.monitoring.repository.DistributorRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/map")
public class MapController {

    @Inject
    private DistributorRepository repository;

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Distributor> getMapData() {
        
        checkForBrokenDistributors();
        
        return repository.findAll();
    }

    private void checkForBrokenDistributors() {

        List<Distributor> all = repository.findAll();
        java.time.LocalDateTime limit = java.time.LocalDateTime.now().minusMinutes(3);

        for (Distributor d : all) {
           
            if (!"In Manutenzione".equalsIgnoreCase(d.getStatus()) && 
                (d.getLastHeartbeat() == null || d.getLastHeartbeat().isBefore(limit))) {
                
                // Lo marchiamo come guasto nel DB
                repository.updateStatus(d.getId(), "Broken");
            }
        }
    }
}