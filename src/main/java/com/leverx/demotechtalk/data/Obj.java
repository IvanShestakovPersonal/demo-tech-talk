package com.leverx.demotechtalk.data;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "DATA")
@Data
public class Obj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(name = "nm")
    private String name;
    
    @Column(name = "desc", length = 1000)
    private String description;
    
    @Column(name = "val")
    private Double value;
    
    @Column(name = "active")
    private Boolean isActive;
    
    @Column(name = "dt")
    @Temporal(TemporalType.TIMESTAMP)
    private Date date;
    
    // Bad practice: public field
    public String status;
    
    // Bad practice: no encapsulation
    public void doSomething() {
        if (isActive) {
            status = "DONE";
        } else {
            status = "PENDING";
        }
    }
    
    // Bad practice: mixing concerns
    public Double calculateTax() {
        return value * 0.2;
    }
}