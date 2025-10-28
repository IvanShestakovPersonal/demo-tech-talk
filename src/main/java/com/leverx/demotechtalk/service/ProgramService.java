package com.leverx.demotechtalk.service;

import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.repo.ProgramRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ProgramService {
    
    // Bad practice: field injection
    @Autowired
    private ProgramRepo programRepo;
    
    // Bad practice: no transaction management
    public Program saveProgram(Program program) {
        // Bad practice: business logic in service method
        if (program.getName() == null || program.getName().isEmpty()) {
            program.setName("Default Program");
        }
        
        // Bad practice: setting values that should be set by the client
        if (program.getCreationDate() == null) {
            program.setCreationDate(new Date());
        }
        
        // Bad practice: direct access to public field
        program.status = "NEW";
        
        // Bad practice: setting values that should be set by the client
        if (program.getIsHijacked() == null) {
            program.setIsHijacked(false);
        }
        
        return programRepo.save(program);
    }
    
    // Bad practice: method doing too many things
    public List<Program> processAndGetAllPrograms() {
        List<Program> programs = programRepo.getAllPrograms();
        
        // Bad practice: business logic that should be in a separate method
        for (Program program : programs) {
            if (program.getIsActive() != null && program.getIsActive()) {
                // Bad practice: direct manipulation of entity state
                program.setDescription(program.getDescription() + " - Active");
                program.status = "OPERATIONAL";
                programRepo.save(program); // Bad practice: saving inside a loop
            } else {
                program.setDescription(program.getDescription() + " - Inactive");
                program.status = "DORMANT";
                programRepo.save(program); // Bad practice: saving inside a loop
            }
        }
        
        return programs;
    }
    
    // Bad practice: duplicated code from above method
    public List<Program> getActivePrograms(Double minPower) {
        List<Program> programs = programRepo.findActiveProgramsWithPowerGreaterThan(minPower);
        
        // Duplicated code
        for (Program program : programs) {
            program.setDescription(program.getDescription() + " - Active");
            program.status = "OPERATIONAL";
            programRepo.save(program); // Bad practice: saving inside a loop
        }
        
        return programs;
    }
    
    // Bad practice: overly complex method with multiple responsibilities
    public List<String> getProgramStatistics() {
        List<Program> allPrograms = programRepo.findAll();
        List<String> stats = new ArrayList<>();
        
        // Calculate average power
        double sum = 0;
        for (Program program : allPrograms) {
            sum += program.getPower() != null ? program.getPower() : 0;
        }
        double avg = allPrograms.isEmpty() ? 0 : sum / allPrograms.size();
        stats.add("Average power: " + avg);
        
        // Count active programs
        int activeCount = 0;
        for (Program program : allPrograms) {
            if (program.getIsActive() != null && program.getIsActive()) {
                activeCount++;
            }
        }
        stats.add("Active programs: " + activeCount);
        
        // Count hijacked programs
        int hijackedCount = 0;
        for (Program program : allPrograms) {
            if (program.getIsHijacked() != null && program.getIsHijacked()) {
                hijackedCount++;
            }
        }
        stats.add("Hijacked programs: " + hijackedCount);
        
        // Get highest power
        double maxPower = 0;
        for (Program program : allPrograms) {
            if (program.getPower() != null && program.getPower() > maxPower) {
                maxPower = program.getPower();
            }
        }
        stats.add("Highest power: " + maxPower);
        
        return stats;
    }
    
    // Bad practice: exception swallowing
    public Program getProgramById(Long id) {
        try {
            return programRepo.findById(id).orElse(null);
        } catch (Exception e) {
            // Bad practice: swallowing exception
            System.out.println("Error getting program: " + e.getMessage());
            return null;
        }
    }
    
    // Bad practice: inefficient implementation
    public List<String> getAllProgramNames() {
        List<Program> allPrograms = programRepo.findAll(); // Bad practice: fetching all objects just to get names
        List<String> names = new ArrayList<>();
        
        for (Program program : allPrograms) {
            names.add(program.getName());
        }
        
        return names;
    }
    
    // Bad practice: method with side effects and no proper error handling
    public boolean toggleHijackStatus(Long id) {
        Program program = getProgramById(id);
        if (program != null) {
            program.setIsHijacked(!program.getIsHijacked());
            program.status = program.getIsHijacked() ? "HIJACKED" : "OPERATIONAL";
            programRepo.save(program);
            return true;
        }
        return false;
    }
}