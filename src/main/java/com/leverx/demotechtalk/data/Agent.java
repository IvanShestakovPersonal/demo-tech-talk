package com.leverx.demotechtalk.data;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "AGENTS")
@Data
public class Agent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(name = "nm")
    private String name;
    
    @Column(name = "desc", length = 1000)
    private String description;
    
    @Column(name = "str")
    private Double strength;
    
    @Column(name = "active")
    private Boolean isActive;
    
    @Column(name = "dt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date creationDate;
    
    // Bad practice: public field
    public String status;
    
    // Bad practice: public field for target program
    public Long targetProgramId;
    
    // Bad practice: no encapsulation
    public void hunt() {
        if (isActive) {
            status = "HUNTING";
        } else {
            status = "DORMANT";
        }
    }
    
    // Bad practice: mixing concerns
    public Double calculateDangerLevel() {
        return strength * 0.8;
    }
    
    // Bad practice: method with side effects and no proper error handling
    public void hijackProgram(Program program) {
        if (program != null) {
            program.isHijacked = true;
            program.status = "HIJACKED";
            targetProgramId = program.getId();
        }
    }
}