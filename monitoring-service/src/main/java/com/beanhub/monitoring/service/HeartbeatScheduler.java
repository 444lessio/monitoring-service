package com.beanhub.monitoring.service;

import com.beanhub.monitoring.repository.DistributorRepository;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

@Singleton 
@Startup   
public class HeartbeatScheduler {

    @Inject
    private DistributorRepository repository;

    
    @Schedule(hour = "*", minute = "*", second = "*/30", persistent = false)
    public void monitorDistributors() {
       
        repository.checkBrokenDistributors();
    }
}