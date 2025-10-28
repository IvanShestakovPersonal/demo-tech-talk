package com.leverx.demotechtalk.repo;

import com.leverx.demotechtalk.data.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ProgramRepo extends JpaRepository<Program, Long> {
    
    // Bad practice: inefficient query fetching all records
    @Query("SELECT p FROM Program p")
    List<Program> getAllPrograms();
    
    // Bad practice: inconsistent naming
    List<Program> findByName(String nm);
    
    // Bad practice: overly complex query when Spring Data JPA could handle it
    @Query("SELECT p FROM Program p WHERE p.isActive = true AND p.power > ?1")
    List<Program> findActiveProgramsWithPowerGreaterThan(Double pwr);
    
    // Bad practice: using native query unnecessarily
    @Query(value = "SELECT * FROM PROGRAMS WHERE dt BETWEEN ?1 AND ?2", nativeQuery = true)
    List<Program> findByCreationDateBetween(Date start, Date end);
    
    // Bad practice: inefficient query that could use pagination
    @Query("SELECT p FROM Program p ORDER BY p.power DESC")
    List<Program> findAllOrderByPowerDesc();
    
    // Bad practice: mixing concerns in repository
    default void updateStatus(Long id, String status) {
        Program program = findById(id).orElse(null);
        if (program != null) {
            program.status = status;
            save(program);
        }
    }
    
    // Bad practice: inefficient query for hijacked programs
    @Query("SELECT p FROM Program p WHERE p.isHijacked = true")
    List<Program> findHijackedPrograms();
}