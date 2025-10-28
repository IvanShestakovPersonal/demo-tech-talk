package com.leverx.demotechtalk.repo;

import com.leverx.demotechtalk.data.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AgentRepo extends JpaRepository<Agent, Long> {
    
    // Bad practice: inefficient query fetching all records
    @Query("SELECT a FROM Agent a")
    List<Agent> getAllAgents();
    
    // Bad practice: inconsistent naming
    List<Agent> findByName(String nm);
    
    // Bad practice: overly complex query when Spring Data JPA could handle it
    @Query("SELECT a FROM Agent a WHERE a.isActive = true AND a.strength > ?1")
    List<Agent> findActiveAgentsWithStrengthGreaterThan(Double str);
    
    // Bad practice: using native query unnecessarily
    @Query(value = "SELECT * FROM AGENTS WHERE dt BETWEEN ?1 AND ?2", nativeQuery = true)
    List<Agent> findByCreationDateBetween(Date start, Date end);
    
    // Bad practice: inefficient query that could use pagination
    @Query("SELECT a FROM Agent a ORDER BY a.strength DESC")
    List<Agent> findAllOrderByStrengthDesc();
    
    // Bad practice: mixing concerns in repository
    default void updateStatus(Long id, String status) {
        Agent agent = findById(id).orElse(null);
        if (agent != null) {
            agent.status = status;
            save(agent);
        }
    }
    
    // Bad practice: inefficient query for hunting agents
    @Query("SELECT a FROM Agent a WHERE a.status = 'HUNTING'")
    List<Agent> findHuntingAgents();
    
    // Bad practice: inefficient query for agents targeting a specific program
    @Query("SELECT a FROM Agent a WHERE a.targetProgramId = ?1")
    List<Agent> findAgentsTargetingProgram(Long programId);
}