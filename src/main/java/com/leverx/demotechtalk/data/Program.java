package com.leverx.demotechtalk.data;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "PROGRAMS")
@Data
public class Program {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(name = "nm")
    private String name;
    
    @Column(name = "desc", length = 1000)
    private String description;
    
    @Column(name = "pwr")
    private Double power;
    
    @Column(name = "active")
    private Boolean isActive;
    
    @Column(name = "dt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date creationDate;
    
    // Bad practice: public field
    public String status;
    
    // Bad practice: no encapsulation
    public void performAction() {
        if (isActive) {
            status = "OPERATIONAL";
        } else {
            status = "DORMANT";
        }
    }
    
    // Bad practice: mixing concerns
    public Double calculateThreatLevel() {
        return power * 0.3;
    }
    
    // Bad practice: public field for hijack status
    public Boolean isHijacked;
}