package com.leverx.demotechtalk.service;

import com.leverx.demotechtalk.data.Agent;
import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.data.Simulation;
import com.leverx.demotechtalk.repo.AgentRepo;
import com.leverx.demotechtalk.repo.ProgramRepo;
import com.leverx.demotechtalk.repo.SimulationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SimulationService {
    
    // Bad practice: field injection
    @Autowired
    private SimulationRepo simulationRepo;
    
    // Bad practice: field injection
    @Autowired
    private ProgramRepo programRepo;
    
    // Bad practice: field injection
    @Autowired
    private AgentRepo agentRepo;
    
    // Bad practice: no transaction management
    public Simulation saveSimulation(Simulation simulation) {
        // Bad practice: business logic in service method
        if (simulation.getName() == null || simulation.getName().isEmpty()) {
            simulation.setName("Default Simulation");
        }
        
        // Bad practice: setting values that should be set by the client
        if (simulation.getStartDate() == null) {
            simulation.setStartDate(new Date());
        }
        
        // Bad practice: direct access to public field
        simulation.status = "NEW";
        
        return simulationRepo.save(simulation);
    }
    
    // Bad practice: method doing too many things
    public List<Simulation> processAndGetAllSimulations() {
        List<Simulation> simulations = simulationRepo.getAllSimulations();
        
        // Bad practice: business logic that should be in a separate method
        for (Simulation simulation : simulations) {
            if (simulation.getIsActive() != null && simulation.getIsActive()) {
                // Bad practice: direct manipulation of entity state
                simulation.setDescription(simulation.getDescription() + " - Active");
                simulation.status = "RUNNING";
                simulationRepo.save(simulation); // Bad practice: saving inside a loop
            } else {
                simulation.setDescription(simulation.getDescription() + " - Inactive");
                simulation.status = "STOPPED";
                simulationRepo.save(simulation); // Bad practice: saving inside a loop
            }
        }
        
        return simulations;
    }
    
    // Bad practice: duplicated code from above method
    public List<Simulation> getActiveSimulations(Double minDifficulty) {
        List<Simulation> simulations = simulationRepo.findActiveSimulationsWithDifficultyGreaterThan(minDifficulty);
        
        // Duplicated code
        for (Simulation simulation : simulations) {
            simulation.setDescription(simulation.getDescription() + " - Active");
            simulation.status = "RUNNING";
            simulationRepo.save(simulation); // Bad practice: saving inside a loop
        }
        
        return simulations;
    }
    
    // Bad practice: overly complex method with multiple responsibilities
    public List<String> getSimulationStatistics() {
        List<Simulation> allSimulations = simulationRepo.findAll();
        List<String> stats = new ArrayList<>();
        
        // Calculate average difficulty
        double sum = 0;
        for (Simulation simulation : allSimulations) {
            sum += simulation.getDifficulty() != null ? simulation.getDifficulty() : 0;
        }
        double avg = allSimulations.isEmpty() ? 0 : sum / allSimulations.size();
        stats.add("Average difficulty: " + avg);
        
        // Count active simulations
        int activeCount = 0;
        for (Simulation simulation : allSimulations) {
            if (simulation.getIsActive() != null && simulation.getIsActive()) {
                activeCount++;
            }
        }
        stats.add("Active simulations: " + activeCount);
        
        // Count running simulations
        int runningCount = 0;
        for (Simulation simulation : allSimulations) {
            if ("RUNNING".equals(simulation.status)) {
                runningCount++;
            }
        }
        stats.add("Running simulations: " + runningCount);
        
        // Get highest difficulty
        double maxDifficulty = 0;
        for (Simulation simulation : allSimulations) {
            if (simulation.getDifficulty() != null && simulation.getDifficulty() > maxDifficulty) {
                maxDifficulty = simulation.getDifficulty();
            }
        }
        stats.add("Highest difficulty: " + maxDifficulty);
        
        return stats;
    }
    
    // Bad practice: exception swallowing
    public Simulation getSimulationById(Long id) {
        try {
            return simulationRepo.findById(id).orElse(null);
        } catch (Exception e) {
            // Bad practice: swallowing exception
            System.out.println("Error getting simulation: " + e.getMessage());
            return null;
        }
    }
    
    // Bad practice: inefficient implementation
    public List<String> getAllSimulationNames() {
        List<Simulation> allSimulations = simulationRepo.findAll(); // Bad practice: fetching all objects just to get names
        List<String> names = new ArrayList<>();
        
        for (Simulation simulation : allSimulations) {
            names.add(simulation.getName());
        }
        
        return names;
    }
    
    // Bad practice: method with side effects and poor implementation
    public boolean addProgramToSimulation(Long simulationId, Long programId) {
        Simulation simulation = getSimulationById(simulationId);
        Program program = programRepo.findById(programId).orElse(null);
        
        if (simulation != null && program != null) {
            // Bad practice: direct manipulation of entity state
            simulation.addProgram(program);
            simulationRepo.save(simulation);
            return true;
        }
        return false;
    }
    
    // Bad practice: method with side effects and poor implementation
    public boolean addAgentToSimulation(Long simulationId, Long agentId) {
        Simulation simulation = getSimulationById(simulationId);
        Agent agent = agentRepo.findById(agentId).orElse(null);
        
        if (simulation != null && agent != null) {
            // Bad practice: direct manipulation of entity state
            simulation.addAgent(agent);
            simulationRepo.save(simulation);
            return true;
        }
        return false;
    }
    
    // Bad practice: method with side effects and poor implementation
    public boolean runSimulation(Long id) {
        Simulation simulation = getSimulationById(id);
        if (simulation != null) {
            // Bad practice: direct manipulation of entity state
            simulation.setIsActive(true);
            simulation.runSimulation();
            
            // Bad practice: inefficient parsing of comma-separated IDs
            if (simulation.getProgramIds() != null && !simulation.getProgramIds().isEmpty()) {
                String[] programIdStrings = simulation.getProgramIds().split(",");
                for (String programIdStr : programIdStrings) {
                    try {
                        Long programId = Long.parseLong(programIdStr.trim());
                        Program program = programRepo.findById(programId).orElse(null);
                        if (program != null) {
                            program.setIsActive(true);
                            program.performAction();
                            programRepo.save(program); // Bad practice: saving inside a loop
                        }
                    } catch (NumberFormatException e) {
                        // Bad practice: swallowing exception
                        System.out.println("Invalid program ID: " + programIdStr);
                    }
                }
            }
            
            // Bad practice: duplicated code for agents
            if (simulation.getAgentIds() != null && !simulation.getAgentIds().isEmpty()) {
                String[] agentIdStrings = simulation.getAgentIds().split(",");
                for (String agentIdStr : agentIdStrings) {
                    try {
                        Long agentId = Long.parseLong(agentIdStr.trim());
                        Agent agent = agentRepo.findById(agentId).orElse(null);
                        if (agent != null) {
                            agent.setIsActive(true);
                            agent.hunt();
                            agentRepo.save(agent); // Bad practice: saving inside a loop
                        }
                    } catch (NumberFormatException e) {
                        // Bad practice: swallowing exception
                        System.out.println("Invalid agent ID: " + agentIdStr);
                    }
                }
            }
            
            simulationRepo.save(simulation);
            return true;
        }
        return false;
    }
    
    // Bad practice: method with side effects and poor implementation
    public boolean stopSimulation(Long id) {
        Simulation simulation = getSimulationById(id);
        if (simulation != null) {
            // Bad practice: direct manipulation of entity state
            simulation.setIsActive(false);
            simulation.runSimulation(); // This will set status to STOPPED and update endDate
            simulationRepo.save(simulation);
            return true;
        }
        return false;
    }
}