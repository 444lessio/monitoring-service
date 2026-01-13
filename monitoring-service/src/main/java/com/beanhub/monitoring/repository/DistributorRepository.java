package com.beanhub.monitoring.repository;

import com.beanhub.monitoring.entity.Distributor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class DistributorRepository {

    @PersistenceContext
    private EntityManager em;

 
    public Distributor findById(String id) {
        return em.find(Distributor.class, id); 
    }

    public List<Distributor> findAll() {
        return em.createQuery("SELECT d FROM Distributor d", Distributor.class).getResultList();
    }

    
    @Transactional
    public void save(Distributor distributor) {
        em.persist(distributor); 
    }

    @Transactional
    public void update(Distributor distributor) {
        em.merge(distributor); 
    }

   
    @Transactional
    public void updateStatus(String id, String newStatus) {
        Distributor d = findById(id);
        if (d != null) {
            d.setStatus(newStatus); 
            em.merge(d);
        }
    }

  
    @Transactional
    public void updateHeartbeat(String id) {
        Distributor d = findById(id);
        if (d != null) {
            d.setLastHeartbeat(LocalDateTime.now());
           
            if ("broken".equalsIgnoreCase(d.getStatus())) {
                d.setStatus("active"); 
            }
            em.merge(d);
        }
    }

 
    @Transactional
    public void checkBrokenDistributors() {
       
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(3); 

      
        int updatedCount = em.createQuery(
            "UPDATE Distributor d SET d.status = 'guasto' " + 
            "WHERE d.lastHeartbeat < :threshold " +
            "AND d.status != 'in manutenzione'" 
        )
        .setParameter("threshold", threshold)
        .executeUpdate();
        
        if (updatedCount > 0) {
            System.out.println("Tracking: " + updatedCount + " distributors marked as Broken"); 
        }
    }

    
    @Transactional
    public void deleteById(String id) {
        Distributor d = findById(id);
        if (d != null) {
            em.remove(d); 
        }
    }
}