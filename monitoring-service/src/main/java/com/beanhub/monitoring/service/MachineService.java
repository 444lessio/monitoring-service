package com.beanhub.monitoring.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;


@ApplicationScoped
public class MachineService {

 
    private Map<String, Long> machineUserMap = new ConcurrentHashMap<>();
    

    private Map<String, String> machineUserNameMap = new ConcurrentHashMap<>();


    private Map<String, Double> machineCreditMap = new ConcurrentHashMap<>();


    public void connectUser(String machineId, Long userId, String userName, Double credit) {
        machineUserMap.put(machineId, userId);
        machineUserNameMap.put(machineId, userName);
        machineCreditMap.put(machineId, credit);
        System.out.println("SERVER: User " + userName + " Connected to the machine " + machineId);
    }

   
    public void disconnectUser(String machineId) {
        machineUserMap.remove(machineId);
        machineUserNameMap.remove(machineId);
        machineCreditMap.remove(machineId);
        System.out.println("SERVER: Machine " + machineId + " released.");
    }


    public Map<String, Object> getMachineStatus(String machineId) {
        Map<String, Object> status = new ConcurrentHashMap<>();
        status.put("machineId", machineId);
        
        Long userId = machineUserMap.get(machineId);
        
        if (userId != null) {
            status.put("userId", userId);
            status.put("userName", machineUserNameMap.get(machineId));
            status.put("credit", machineCreditMap.get(machineId));
            status.put("status", "BUSY");
        } else {
            status.put("status", "AVAILABLE");
        }
        
        return status;
    }
}