package com.beanhub.monitoring.resources;

import com.beanhub.monitoring.service.MonitoringService;
import com.beanhub.monitoring.dto.DistributorDTO; 

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@Path("/sync")
public class SyncResource {

    @Inject
    private MonitoringService monitoringService;

    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response upsertDistributor(DistributorDTO dto) {
        System.out.println("Jakarta [SYNC RECEIVED]: Update request for ID " + dto.getId());
        
        try {
            
            monitoringService.saveOrUpdate(dto);
            return Response.ok("Sync complete").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("Jakarta DB Error").build();
        }
    }

    
   @DELETE
    @Path("/{id}")
    public Response deleteDistributor(@PathParam("id") String id) {
        System.out.println("Jakarta [DELETE RECEIVED]: Request ID deletion " + id);

        try {
           
            boolean deleted = monitoringService.deleteById(id); 
            
            if (deleted) {
                return Response.ok("Deletion occurred").build();
            } else {
               
                System.out.println("Jakarta [WARN]: ID " + id + " not found in DB.");
                return Response.status(Response.Status.NOT_FOUND).entity("ID not found").build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("Internal Error " + e.getMessage()).build();
        }
    }
}