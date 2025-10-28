package com.leverx.demotechtalk.service;

import com.leverx.demotechtalk.data.Obj;
import com.leverx.demotechtalk.repo.ObjRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ObjService {
    
    // Bad practice: field injection
    @Autowired
    private ObjRepo objRepo;
    
    // Bad practice: no transaction management
    public Obj saveObj(Obj obj) {
        // Bad practice: business logic in service method
        if (obj.getName() == null || obj.getName().isEmpty()) {
            obj.setName("Default");
        }
        
        // Bad practice: setting values that should be set by the client
        if (obj.getDate() == null) {
            obj.setDate(new Date());
        }
        
        // Bad practice: direct access to public field
        obj.status = "NEW";
        
        return objRepo.save(obj);
    }
    
    // Bad practice: method doing too many things
    public List<Obj> processAndGetAllObjs() {
        List<Obj> objs = objRepo.getAllObjs();
        
        // Bad practice: business logic that should be in a separate method
        for (Obj obj : objs) {
            if (obj.getIsActive() != null && obj.getIsActive()) {
                // Bad practice: direct manipulation of entity state
                obj.setDescription(obj.getDescription() + " - Active");
                obj.status = "ACTIVE";
                objRepo.save(obj); // Bad practice: saving inside a loop
            } else {
                obj.setDescription(obj.getDescription() + " - Inactive");
                obj.status = "INACTIVE";
                objRepo.save(obj); // Bad practice: saving inside a loop
            }
        }
        
        return objs;
    }
    
    // Bad practice: duplicated code from above method
    public List<Obj> getActiveObjs(Double minValue) {
        List<Obj> objs = objRepo.findActiveObjsWithValueGreaterThan(minValue);
        
        // Duplicated code
        for (Obj obj : objs) {
            obj.setDescription(obj.getDescription() + " - Active");
            obj.status = "ACTIVE";
            objRepo.save(obj); // Bad practice: saving inside a loop
        }
        
        return objs;
    }
    
    // Bad practice: overly complex method with multiple responsibilities
    public List<String> getObjStatistics() {
        List<Obj> allObjs = objRepo.findAll();
        List<String> stats = new ArrayList<>();
        
        // Calculate average value
        double sum = 0;
        for (Obj obj : allObjs) {
            sum += obj.getValue() != null ? obj.getValue() : 0;
        }
        double avg = allObjs.isEmpty() ? 0 : sum / allObjs.size();
        stats.add("Average value: " + avg);
        
        // Count active objects
        int activeCount = 0;
        for (Obj obj : allObjs) {
            if (obj.getIsActive() != null && obj.getIsActive()) {
                activeCount++;
            }
        }
        stats.add("Active objects: " + activeCount);
        
        // Get highest value
        double maxValue = 0;
        for (Obj obj : allObjs) {
            if (obj.getValue() != null && obj.getValue() > maxValue) {
                maxValue = obj.getValue();
            }
        }
        stats.add("Highest value: " + maxValue);
        
        return stats;
    }
    
    // Bad practice: exception swallowing
    public Obj getObjById(Long id) {
        try {
            return objRepo.findById(id).orElse(null);
        } catch (Exception e) {
            // Bad practice: swallowing exception
            System.out.println("Error getting obj: " + e.getMessage());
            return null;
        }
    }
    
    // Bad practice: inefficient implementation
    public List<String> getAllObjNames() {
        List<Obj> allObjs = objRepo.findAll(); // Bad practice: fetching all objects just to get names
        List<String> names = new ArrayList<>();
        
        for (Obj obj : allObjs) {
            names.add(obj.getName());
        }
        
        return names;
    }
}