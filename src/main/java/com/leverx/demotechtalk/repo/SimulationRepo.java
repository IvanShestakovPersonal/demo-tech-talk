package com.leverx.demotechtalk.repo;

import com.leverx.demotechtalk.data.Simulation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SimulationRepo extends JpaRepository<Simulation, Long> {
    
    // Bad practice: inefficient query fetching all records
    @Query("SELECT s FROM Simulation s")
    List<Simulation> getAllSimulations();
    
    // Bad practice: inconsistent naming
    List<Simulation> findByName(String nm);
    
    // Bad practice: overly complex query when Spring Data JPA could handle it
    @Query("SELECT s FROM Simulation s WHERE s.isActive = true AND s.difficulty > ?1")
    List<Simulation> findActiveSimulationsWithDifficultyGreaterThan(Double diff);
    
    // Bad practice: using native query unnecessarily
    @Query(value = "SELECT * FROM SIMULATIONS WHERE start_dt BETWEEN ?1 AND ?2", nativeQuery = true)
    List<Simulation> findByStartDateBetween(Date start, Date end);
    
    // Bad practice: inefficient query that could use pagination
    @Query("SELECT s FROM Simulation s ORDER BY s.difficulty DESC")
    List<Simulation> findAllOrderByDifficultyDesc();
    
    // Bad practice: mixing concerns in repository
    default void updateStatus(Long id, String status) {
        Simulation simulation = findById(id).orElse(null);
        if (simulation != null) {
            simulation.status = status;
            save(simulation);
        }
    }
    
    // Bad practice: inefficient query for running simulations
    @Query("SELECT s FROM Simulation s WHERE s.status = 'RUNNING'")
    List<Simulation> findRunningSimulations();
    
    // Bad practice: inefficient query using LIKE with concatenation
    @Query("SELECT s FROM Simulation s WHERE s.programIds LIKE CONCAT('%', ?1, '%')")
    List<Simulation> findSimulationsContainingProgram(String programId);
    
    // Bad practice: inefficient query using LIKE with concatenation
    @Query("SELECT s FROM Simulation s WHERE s.agentIds LIKE CONCAT('%', ?1, '%')")
    List<Simulation> findSimulationsContainingAgent(String agentId);
}