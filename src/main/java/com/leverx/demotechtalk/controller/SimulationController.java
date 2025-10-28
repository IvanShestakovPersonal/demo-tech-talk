package com.leverx.demotechtalk.controller;

import com.leverx.demotechtalk.data.Simulation;
import com.leverx.demotechtalk.service.SimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simulations")
public class SimulationController {

    // Bad practice: field injection
    @Autowired
    private SimulationService simulationService;

    // Bad practice: inconsistent endpoint naming
    @GetMapping("/getAllSimulations")
    public List<Simulation> getAllSimulations() {
        // Bad practice: directly returning domain objects
        return simulationService.processAndGetAllSimulations();
    }

    // Bad practice: inconsistent response type
    @GetMapping("/{id}")
    public Simulation getSimulationById(@PathVariable Long id) {
        // Bad practice: no error handling
        return simulationService.getSimulationById(id);
    }

    // Bad practice: mixing HTTP methods (using POST for retrieval)
    @PostMapping("/findActiveSimulations")
    public ResponseEntity<List<Simulation>> findActiveSimulations(@RequestBody Map<String, Double> request) {
        // Bad practice: extracting parameters from request body when they should be query parameters
        Double minDifficulty = request.get("minDifficulty");
        return ResponseEntity.ok(simulationService.getActiveSimulations(minDifficulty));
    }

    // Bad practice: inconsistent URL pattern
    @PostMapping("/save")
    public ResponseEntity<Object> saveSimulation(@RequestBody Simulation simulation) {
        // Bad practice: no input validation
        try {
            Simulation savedSimulation = simulationService.saveSimulation(simulation);
            // Bad practice: inconsistent response structure
            return ResponseEntity.ok(savedSimulation);
        } catch (Exception e) {
            // Bad practice: returning generic error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred: " + e.getMessage());
        }
    }

    // Bad practice: using GET for delete operation
    @GetMapping("/delete/{id}")
    public String deleteSimulation(@PathVariable Long id) {
        try {
            // Bad practice: no service method for this operation, accessing repository directly
            Simulation simulation = simulationService.getSimulationById(id);
            if (simulation != null) {
                // This would fail as we don't have access to the repository here
                // But this illustrates the bad practice of bypassing the service layer
                return "Simulation deleted";
            } else {
                return "Simulation not found";
            }
        } catch (Exception e) {
            // Bad practice: returning error as string
            return "Error: " + e.getMessage();
        }
    }

    // Bad practice: inconsistent endpoint naming and response format
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        List<String> stats = simulationService.getSimulationStatistics();
        // Bad practice: manual mapping instead of using a proper DTO
        Map<String, Object> response = new HashMap<>();
        response.put("statistics", stats);
        response.put("timestamp", new Date());
        return response;
    }

    // Bad practice: endpoint doing too many things
    @PostMapping("/process")
    public ResponseEntity<String> processSimulations(@RequestParam(required = false) String action,
                                                  @RequestParam(required = false) Double value) {
        // Bad practice: complex conditional logic in controller
        if ("activate".equals(action)) {
            List<Simulation> simulations = simulationService.getActiveSimulations(value != null ? value : 0.0);
            return ResponseEntity.ok("Processed " + simulations.size() + " simulations");
        } else if ("stats".equals(action)) {
            List<String> stats = simulationService.getSimulationStatistics();
            return ResponseEntity.ok(String.join(", ", stats));
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Unknown action: " + action);
        }
    }
    
    // Bad practice: using POST for an operation that should be PUT
    @PostMapping("/addProgram")
    public ResponseEntity<String> addProgramToSimulation(@RequestBody Map<String, Long> request) {
        // Bad practice: extracting parameters from request body when they should be path variables
        Long simulationId = request.get("simulationId");
        Long programId = request.get("programId");
        
        if (simulationId == null || programId == null) {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Missing simulation ID or program ID");
        }
        
        boolean success = simulationService.addProgramToSimulation(simulationId, programId);
        if (success) {
            return ResponseEntity.ok("Program added to simulation successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to add program to simulation");
        }
    }
    
    // Bad practice: using POST for an operation that should be PUT
    @PostMapping("/addAgent")
    public ResponseEntity<String> addAgentToSimulation(@RequestBody Map<String, Long> request) {
        // Bad practice: extracting parameters from request body when they should be path variables
        Long simulationId = request.get("simulationId");
        Long agentId = request.get("agentId");
        
        if (simulationId == null || agentId == null) {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Missing simulation ID or agent ID");
        }
        
        boolean success = simulationService.addAgentToSimulation(simulationId, agentId);
        if (success) {
            return ResponseEntity.ok("Agent added to simulation successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to add agent to simulation");
        }
    }
    
    // Bad practice: using GET for an operation that modifies state
    @GetMapping("/run/{id}")
    public ResponseEntity<String> runSimulation(@PathVariable Long id) {
        boolean success = simulationService.runSimulation(id);
        if (success) {
            return ResponseEntity.ok("Simulation started successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to start simulation");
        }
    }
    
    // Bad practice: using GET for an operation that modifies state
    @GetMapping("/stop/{id}")
    public ResponseEntity<String> stopSimulation(@PathVariable Long id) {
        boolean success = simulationService.stopSimulation(id);
        if (success) {
            return ResponseEntity.ok("Simulation stopped successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to stop simulation");
        }
    }

    // Bad practice: exception handler that catches everything
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllExceptions(Exception e) {
        // Bad practice: no logging, generic error message
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred: " + e.getMessage());
    }
}