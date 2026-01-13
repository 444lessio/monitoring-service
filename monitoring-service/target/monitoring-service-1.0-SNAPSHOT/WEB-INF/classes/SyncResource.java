package com.beanhub.monitoring.resources;

import com.beanhub.monitoring.service.MonitoringService; // Il tuo service DB interno
import com.beanhub.monitoring.dto.DistributorDTO; // Un DTO semplice per ricevere i dati JSON

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Questo risponde all'URL: .../api/sync
@Path("/sync")
public class SyncResource {

    @Inject
    private MonitoringService monitoringService;

    // 1. GESTIONE AGGIUNTA E AGGIORNAMENTO (POST)
    // Riceve il JSON inviato dal tuo SyncService.java
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response upsertDistributor(DistributorDTO dto) {
        System.out.println("Jakarta [SYNC RECEIVED]: Richiesta update per ID " + dto.getId());
        
        try {
            // Logica "Upsert": Se esiste aggiorna, se no crea
            monitoringService.saveOrUpdate(dto);
            return Response.ok("Sincronizzazione completata").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("Errore DB Jakarta").build();
        }
    }

    // 2. GESTIONE ELIMINAZIONE (DELETE)
    // Risponde a: DELETE .../api/sync/{id}
   @DELETE
    @Path("/{id}")
    public Response deleteDistributor(@PathParam("id") String id) {
        System.out.println("Jakarta [DELETE RECEIVED]: Richiesta eliminazione ID " + id);

        try {
            // 🔴 CORREZIONE: Non convertire in Long se l'ID contiene lettere (es. "D-8")
            // Passiamo direttamente la stringa al service
            boolean deleted = monitoringService.deleteById(id); 
            
            if (deleted) {
                return Response.ok("Eliminazione avvenuta").build();
            } else {
                // Se arriva qui, la query è stata eseguita ma non ha trovato "D-8" nel DB
                System.out.println("Jakarta [WARN]: ID " + id + " non trovato nel DB.");
                return Response.status(Response.Status.NOT_FOUND).entity("ID non trovato").build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("Errore interno: " + e.getMessage()).build();
        }
    }
}