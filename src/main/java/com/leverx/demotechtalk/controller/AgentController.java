package com.leverx.demotechtalk.controller;

import com.leverx.demotechtalk.data.Agent;
import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.service.AgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    // Bad practice: field injection
    @Autowired
    private AgentService agentService;

    // Bad practice: inconsistent endpoint naming
    @GetMapping("/getAllAgents")
    public List<Agent> getAllAgents() {
        // Bad practice: directly returning domain objects
        return agentService.processAndGetAllAgents();
    }

    // Bad practice: inconsistent response type
    @GetMapping("/{id}")
    public Agent getAgentById(@PathVariable Long id) {
        // Bad practice: no error handling
        return agentService.getAgentById(id);
    }

    // Bad practice: mixing HTTP methods (using POST for retrieval)
    @PostMapping("/findActiveAgents")
    public ResponseEntity<List<Agent>> findActiveAgents(@RequestBody Map<String, Double> request) {
        // Bad practice: extracting parameters from request body when they should be query parameters
        Double minStrength = request.get("minStrength");
        return ResponseEntity.ok(agentService.getActiveAgents(minStrength));
    }

    // Bad practice: inconsistent URL pattern
    @PostMapping("/save")
    public ResponseEntity<Object> saveAgent(@RequestBody Agent agent) {
        // Bad practice: no input validation
        try {
            Agent savedAgent = agentService.saveAgent(agent);
            // Bad practice: inconsistent response structure
            return ResponseEntity.ok(savedAgent);
        } catch (Exception e) {
            // Bad practice: returning generic error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred: " + e.getMessage());
        }
    }

    // Bad practice: using GET for delete operation
    @GetMapping("/delete/{id}")
    public String deleteAgent(@PathVariable Long id) {
        try {
            // Bad practice: no service method for this operation, accessing repository directly
            Agent agent = agentService.getAgentById(id);
            if (agent != null) {
                // This would fail as we don't have access to the repository here
                // But this illustrates the bad practice of bypassing the service layer
                return "Agent deleted";
            } else {
                return "Agent not found";
            }
        } catch (Exception e) {
            // Bad practice: returning error as string
            return "Error: " + e.getMessage();
        }
    }

    // Bad practice: inconsistent endpoint naming and response format
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        List<String> stats = agentService.getAgentStatistics();
        // Bad practice: manual mapping instead of using a proper DTO
        Map<String, Object> response = new HashMap<>();
        response.put("statistics", stats);
        response.put("timestamp", new Date());
        return response;
    }

    // Bad practice: endpoint doing too many things
    @PostMapping("/process")
    public ResponseEntity<String> processAgents(@RequestParam(required = false) String action,
                                             @RequestParam(required = false) Double value) {
        // Bad practice: complex conditional logic in controller
        if ("activate".equals(action)) {
            List<Agent> agents = agentService.getActiveAgents(value != null ? value : 0.0);
            return ResponseEntity.ok("Processed " + agents.size() + " agents");
        } else if ("stats".equals(action)) {
            List<String> stats = agentService.getAgentStatistics();
            return ResponseEntity.ok(String.join(", ", stats));
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Unknown action: " + action);
        }
    }
    
    // Bad practice: using POST for an operation that should be PUT
    @PostMapping("/hijack")
    public ResponseEntity<String> hijackProgram(@RequestBody Map<String, Long> request) {
        // Bad practice: extracting parameters from request body when they should be path variables
        Long agentId = request.get("agentId");
        Long programId = request.get("programId");
        
        if (agentId == null || programId == null) {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Missing agent ID or program ID");
        }
        
        boolean success = agentService.hijackProgram(agentId, programId);
        if (success) {
            return ResponseEntity.ok("Program hijacked successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to hijack program");
        }
    }
    
    // Bad practice: using GET for retrieval of complex data
    @GetMapping("/hijackedPrograms")
    public List<Program> getHijackedPrograms() {
        // Bad practice: directly returning domain objects
        return agentService.getHijackedPrograms();
    }

    // Bad practice: exception handler that catches everything
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAllExceptions(Exception e) {
        // Bad practice: no logging, generic error message
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred: " + e.getMessage());
    }
}