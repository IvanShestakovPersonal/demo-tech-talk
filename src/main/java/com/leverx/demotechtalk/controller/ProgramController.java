package com.leverx.demotechtalk.controller;

import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.service.ProgramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {

    // Bad practice: field injection
    @Autowired
    private ProgramService programService;

    // Bad practice: inconsistent endpoint naming
    @GetMapping("/getAllPrograms")
    public List<Program> getAllPrograms() {
        // Bad practice: directly returning domain objects
        return programService.processAndGetAllPrograms();
    }

    // Bad practice: inconsistent response type
    @GetMapping("/{id}")
    public Program getProgramById(@PathVariable Long id) {
        // Bad practice: no error handling
        return programService.getProgramById(id);
    }

    // Bad practice: mixing HTTP methods (using POST for retrieval)
    @PostMapping("/findActivePrograms")
    public ResponseEntity<List<Program>> findActivePrograms(@RequestBody Map<String, Double> request) {
        // Bad practice: extracting parameters from request body when they should be query parameters
        Double minPower = request.get("minPower");
        return ResponseEntity.ok(programService.getActivePrograms(minPower));
    }

    // Bad practice: inconsistent URL pattern
    @PostMapping("/save")
    public ResponseEntity<Object> saveProgram(@RequestBody Program program) {
        // Bad practice: no input validation
        try {
            Program savedProgram = programService.saveProgram(program);
            // Bad practice: inconsistent response structure
            return ResponseEntity.ok(savedProgram);
        } catch (Exception e) {
            // Bad practice: returning generic error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred: " + e.getMessage());
        }
    }

    // Bad practice: using GET for delete operation
    @GetMapping("/delete/{id}")
    public String deleteProgram(@PathVariable Long id) {
        try {
            // Bad practice: no service method for this operation, accessing repository directly
            Program program = programService.getProgramById(id);
            if (program != null) {
                // This would fail as we don't have access to the repository here
                // But this illustrates the bad practice of bypassing the service layer
                return "Program deleted";
            } else {
                return "Program not found";
            }
        } catch (Exception e) {
            // Bad practice: returning error as string
            return "Error: " + e.getMessage();
        }
    }

    // Bad practice: inconsistent endpoint naming and response format
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        List<String> stats = programService.getProgramStatistics();
        // Bad practice: manual mapping instead of using a proper DTO
        Map<String, Object> response = new HashMap<>();
        response.put("statistics", stats);
        response.put("timestamp", new Date());
        return response;
    }

    // Bad practice: endpoint doing too many things
    @PostMapping("/process")
    public ResponseEntity<String> processPrograms(@RequestParam(required = false) String action,
                                               @RequestParam(required = false) Double value) {
        // Bad practice: complex conditional logic in controller
        if ("activate".equals(action)) {
            List<Program> programs = programService.getActivePrograms(value != null ? value : 0.0);
            return ResponseEntity.ok("Processed " + programs.size() + " programs");
        } else if ("stats".equals(action)) {
            List<String> stats = programService.getProgramStatistics();
            return ResponseEntity.ok(String.join(", ", stats));
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Unknown action: " + action);
        }
    }
    
    // Bad practice: inconsistent endpoint naming and HTTP method
    @GetMapping("/toggleHijack/{id}")
    public ResponseEntity<String> toggleHijackStatus(@PathVariable Long id) {
        boolean success = programService.toggleHijackStatus(id);
        if (success) {
            return ResponseEntity.ok("Hijack status toggled successfully");
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Failed to toggle hijack status");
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