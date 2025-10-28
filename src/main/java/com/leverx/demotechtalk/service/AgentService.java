package com.leverx.demotechtalk.service;

import com.leverx.demotechtalk.data.Agent;
import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.repo.AgentRepo;
import com.leverx.demotechtalk.repo.ProgramRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AgentService {
    
    // Bad practice: field injection
    @Autowired
    private AgentRepo agentRepo;
    
    // Bad practice: field injection
    @Autowired
    private ProgramRepo programRepo;
    
    // Bad practice: no transaction management
    public Agent saveAgent(Agent agent) {
        // Bad practice: business logic in service method
        if (agent.getName() == null || agent.getName().isEmpty()) {
            agent.setName("Agent Smith");
        }
        
        // Bad practice: setting values that should be set by the client
        if (agent.getCreationDate() == null) {
            agent.setCreationDate(new Date());
        }
        
        // Bad practice: direct access to public field
        agent.status = "NEW";
        
        return agentRepo.save(agent);
    }
    
    // Bad practice: method doing too many things
    public List<Agent> processAndGetAllAgents() {
        List<Agent> agents = agentRepo.getAllAgents();
        
        // Bad practice: business logic that should be in a separate method
        for (Agent agent : agents) {
            if (agent.getIsActive() != null && agent.getIsActive()) {
                // Bad practice: direct manipulation of entity state
                agent.setDescription(agent.getDescription() + " - Active");
                agent.status = "HUNTING";
                agentRepo.save(agent); // Bad practice: saving inside a loop
            } else {
                agent.setDescription(agent.getDescription() + " - Inactive");
                agent.status = "DORMANT";
                agentRepo.save(agent); // Bad practice: saving inside a loop
            }
        }
        
        return agents;
    }
    
    // Bad practice: duplicated code from above method
    public List<Agent> getActiveAgents(Double minStrength) {
        List<Agent> agents = agentRepo.findActiveAgentsWithStrengthGreaterThan(minStrength);
        
        // Duplicated code
        for (Agent agent : agents) {
            agent.setDescription(agent.getDescription() + " - Active");
            agent.status = "HUNTING";
            agentRepo.save(agent); // Bad practice: saving inside a loop
        }
        
        return agents;
    }
    
    // Bad practice: overly complex method with multiple responsibilities
    public List<String> getAgentStatistics() {
        List<Agent> allAgents = agentRepo.findAll();
        List<String> stats = new ArrayList<>();
        
        // Calculate average strength
        double sum = 0;
        for (Agent agent : allAgents) {
            sum += agent.getStrength() != null ? agent.getStrength() : 0;
        }
        double avg = allAgents.isEmpty() ? 0 : sum / allAgents.size();
        stats.add("Average strength: " + avg);
        
        // Count active agents
        int activeCount = 0;
        for (Agent agent : allAgents) {
            if (agent.getIsActive() != null && agent.getIsActive()) {
                activeCount++;
            }
        }
        stats.add("Active agents: " + activeCount);
        
        // Count hunting agents
        int huntingCount = 0;
        for (Agent agent : allAgents) {
            if ("HUNTING".equals(agent.status)) {
                huntingCount++;
            }
        }
        stats.add("Hunting agents: " + huntingCount);
        
        // Get highest strength
        double maxStrength = 0;
        for (Agent agent : allAgents) {
            if (agent.getStrength() != null && agent.getStrength() > maxStrength) {
                maxStrength = agent.getStrength();
            }
        }
        stats.add("Highest strength: " + maxStrength);
        
        return stats;
    }
    
    // Bad practice: exception swallowing
    public Agent getAgentById(Long id) {
        try {
            return agentRepo.findById(id).orElse(null);
        } catch (Exception e) {
            // Bad practice: swallowing exception
            System.out.println("Error getting agent: " + e.getMessage());
            return null;
        }
    }
    
    // Bad practice: inefficient implementation
    public List<String> getAllAgentNames() {
        List<Agent> allAgents = agentRepo.findAll(); // Bad practice: fetching all objects just to get names
        List<String> names = new ArrayList<>();
        
        for (Agent agent : allAgents) {
            names.add(agent.getName());
        }
        
        return names;
    }
    
    // Bad practice: method with side effects and no proper error handling
    public boolean hijackProgram(Long agentId, Long programId) {
        Agent agent = getAgentById(agentId);
        Program program = programRepo.findById(programId).orElse(null);
        
        if (agent != null && program != null) {
            // Bad practice: direct manipulation of entity state
            agent.hijackProgram(program);
            
            // Bad practice: saving entities separately
            programRepo.save(program);
            agentRepo.save(agent);
            
            return true;
        }
        return false;
    }
    
    // Bad practice: method with side effects and no proper error handling
    public List<Program> getHijackedPrograms() {
        List<Agent> agents = agentRepo.findAll();
        List<Long> programIds = new ArrayList<>();
        
        // Bad practice: inefficient collection of IDs
        for (Agent agent : agents) {
            if (agent.getTargetProgramId() != null) {
                programIds.add(agent.getTargetProgramId());
            }
        }
        
        // Bad practice: inefficient fetching of programs one by one
        List<Program> hijackedPrograms = new ArrayList<>();
        for (Long id : programIds) {
            Program program = programRepo.findById(id).orElse(null);
            if (program != null) {
                hijackedPrograms.add(program);
            }
        }
        
        return hijackedPrograms;
    }
}