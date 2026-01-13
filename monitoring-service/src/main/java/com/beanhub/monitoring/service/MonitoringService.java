package com.beanhub.monitoring.service;

import com.beanhub.monitoring.dto.DistributorDTO;
import com.beanhub.monitoring.entity.Distributor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;

@ApplicationScoped
public class MonitoringService {

    @PersistenceContext(unitName = "monitoringPU")
    private EntityManager em;

    @Transactional
    public boolean deleteById(String id) {
        try {
           
            Distributor d = em.find(Distributor.class, id);
            if (d != null) {
                em.remove(d);
                em.flush(); 
                System.out.println("[JAKARTA] Distributor deleted:" + id);
                return true;
            }
            System.out.println("[JAKARTA] Attempted deletion of non-existent ID: " + id);
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Transactional
    public void saveOrUpdate(DistributorDTO dto) {
        try {
            Distributor d = em.find(Distributor.class, dto.getId());
            if (d == null) {
               
                d = new Distributor();
                d.setId(dto.getId());
                d.setCity("Palermo"); 
                d.setStatus("attivo");
                d.setLastHeartbeat(LocalDateTime.now());
                em.persist(d);
                System.out.println("[JAKARTA] New registered distributor: " + dto.getId());
            } else {

                d.setStatus("attivo");
                d.setLastHeartbeat(LocalDateTime.now());
                em.merge(d);
            }
        } catch (Exception e) {
            System.err.println("[JAKARTA ERROR] Errore saveOrUpdate: " + e.getMessage());
        }
    }
}