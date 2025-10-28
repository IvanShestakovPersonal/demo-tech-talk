package com.leverx.demotechtalk.data;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "SIMULATIONS")
@Data
public class Simulation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(name = "nm")
    private String name;
    
    @Column(name = "desc", length = 1000)
    private String description;
    
    @Column(name = "diff")
    private Double difficulty;
    
    @Column(name = "active")
    private Boolean isActive;
    
    @Column(name = "start_dt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDate;
    
    @Column(name = "end_dt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endDate;
    
    // Bad practice: public field
    public String status;
    
    // Bad practice: using comma-separated strings instead of proper relationships
    public String programIds;
    
    // Bad practice: using comma-separated strings instead of proper relationships
    public String agentIds;
    
    // Bad practice: no encapsulation
    public void runSimulation() {
        if (isActive) {
            status = "RUNNING";
            startDate = new Date();
        } else {
            status = "STOPPED";
            endDate = new Date();
        }
    }
    
    // Bad practice: mixing concerns
    public Double calculateSuccessRate() {
        // Bad practice: arbitrary calculation with no real meaning
        if (difficulty == null) return 0.0;
        return 100.0 - (difficulty * 10);
    }
    
    // Bad practice: method with side effects and poor implementation
    public void addProgram(Program program) {
        if (program != null) {
            if (programIds == null || programIds.isEmpty()) {
                programIds = program.getId().toString();
            } else {
                programIds += "," + program.getId().toString();
            }
        }
    }
    
    // Bad practice: method with side effects and poor implementation
    public void addAgent(Agent agent) {
        if (agent != null) {
            if (agentIds == null || agentIds.isEmpty()) {
                agentIds = agent.getId().toString();
            } else {
                agentIds += "," + agent.getId().toString();
            }
        }
    }
}