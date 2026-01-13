package com.beanhub.monitoring.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "distributors")
public class Distributor implements Serializable {

    @Id
    
    private String id; 

    private String status;
    private String city;
    
    
    private Double lat;
    private Double lon;

    private LocalDateTime lastHeartbeat;

   
    @Column(name = "`current_user`")
    private String currentUser;

    @Column(name = "`current_credit`")
    private Double currentCredit;

  
    public Distributor() {}

   
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

  
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }

    public LocalDateTime getLastHeartbeat() { return lastHeartbeat; }
    public void setLastHeartbeat(LocalDateTime lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }

    public String getCurrentUser() { return currentUser; }
    public void setCurrentUser(String currentUser) { this.currentUser = currentUser; }

    public Double getCurrentCredit() { return currentCredit; }
    public void setCurrentCredit(Double currentCredit) { this.currentCredit = currentCredit; }
}