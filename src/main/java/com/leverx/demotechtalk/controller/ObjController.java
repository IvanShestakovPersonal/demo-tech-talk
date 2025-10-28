package com.leverx.demotechtalk.controller;

import com.leverx.demotechtalk.data.Obj;
import com.leverx.demotechtalk.service.ObjService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ObjController {

    // Bad practice: field injection
    @Autowired
    private ObjService objService;

    // Bad practice: inconsistent endpoint naming
    @GetMapping("/getAllObjects")
    public List<Obj> getAllObjects() {
        // Bad practice: directly returning domain objects
        return objService.processAndGetAllObjs();
    }

    // Bad practice: inconsistent response type
    @GetMapping("/objects/{id}")
    public Obj getObjectById(@PathVariable Long id) {
        // Bad practice: no error handling
        return objService.getObjById(id);
    }

    // Bad practice: mixing HTTP methods (using POST for retrieval)
    @PostMapping("/findActiveObjects")
    public ResponseEntity<List<Obj>> findActiveObjects(@RequestBody Map<String, Double> request) {
        // Bad practice: extracting parameters from request body when they should be query parameters
        Double minValue = request.get("minValue");
        return ResponseEntity.ok(objService.getActiveObjs(minValue));
    }

    // Bad practice: inconsistent URL pattern
    @PostMapping("/save")
    public ResponseEntity<Object> saveObject(@RequestBody Obj obj) {
        // Bad practice: no input validation
        try {
            Obj savedObj = objService.saveObj(obj);
            // Bad practice: inconsistent response structure
            return ResponseEntity.ok(savedObj);
        } catch (Exception e) {
            // Bad practice: returning generic error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error occurred: " + e.getMessage());
        }
    }

    // Bad practice: using GET for delete operation
    @GetMapping("/delete/{id}")
    public String deleteObject(@PathVariable Long id) {
        try {
            // Bad practice: no service method for this operation, accessing repository directly
            Obj obj = objService.getObjById(id);
            if (obj != null) {
                // This would fail as we don't have access to the repository here
                // But this illustrates the bad practice of bypassing the service layer
                return "Object deleted";
            } else {
                return "Object not found";
            }
        } catch (Exception e) {
            // Bad practice: returning error as string
            return "Error: " + e.getMessage();
        }
    }

    // Bad practice: inconsistent endpoint naming and response format
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        List<String> stats = objService.getObjStatistics();
        // Bad practice: manual mapping instead of using a proper DTO
        Map<String, Object> response = new HashMap<>();
        response.put("statistics", stats);
        response.put("timestamp", new Date());
        return response;
    }

    // Bad practice: endpoint doing too many things
    @PostMapping("/process")
    public ResponseEntity<String> processObjects(@RequestParam(required = false) String action,
                                               @RequestParam(required = false) Double value) {
        // Bad practice: complex conditional logic in controller
        if ("activate".equals(action)) {
            List<Obj> objs = objService.getActiveObjs(value != null ? value : 0.0);
            return ResponseEntity.ok("Processed " + objs.size() + " objects");
        } else if ("stats".equals(action)) {
            List<String> stats = objService.getObjStatistics();
            return ResponseEntity.ok(String.join(", ", stats));
        } else {
            // Bad practice: returning 200 OK for an error condition
            return ResponseEntity.ok("Unknown action: " + action);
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