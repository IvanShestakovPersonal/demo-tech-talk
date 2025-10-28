package com.leverx.demotechtalk.config;

import com.leverx.demotechtalk.data.Agent;
import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.data.Simulation;
import com.leverx.demotechtalk.repo.AgentRepo;
import com.leverx.demotechtalk.repo.ProgramRepo;
import com.leverx.demotechtalk.repo.SimulationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class DataInitializer implements CommandLineRunner {

    // Bad practice: field injection
    @Autowired
    private ProgramRepo programRepo;
    
    // Bad practice: field injection
    @Autowired
    private AgentRepo agentRepo;
    
    // Bad practice: field injection
    @Autowired
    private SimulationRepo simulationRepo;

    @Override
    public void run(String... args) throws Exception {
        // Bad practice: no transaction management
        loadData();
    }

    // Bad practice: method with side effects
    private void loadData() {
        // Create Programs
        // Bad practice: hardcoded values
        Program program1 = new Program();
        program1.setName("Neo");
        program1.setDescription("The One, a hacker who discovers the Matrix");
        program1.setPower(100.0);
        program1.setIsActive(true);
        program1.setCreationDate(new Date());
        program1.status = "OPERATIONAL"; // Bad practice: direct access to public field
        program1.setIsHijacked(false);
        programRepo.save(program1);

        Program program2 = new Program();
        program2.setName("Trinity");
        program2.setDescription("A skilled hacker and Neo's ally");
        program2.setPower(85.0);
        program2.setIsActive(true);
        program2.setCreationDate(new Date());
        program2.status = "OPERATIONAL";
        program2.setIsHijacked(false);
        programRepo.save(program2);

        // Bad practice: duplicated code
        Program program3 = new Program();
        program3.setName("Morpheus");
        program3.setDescription("Leader of the resistance and mentor to Neo");
        program3.setPower(90.0);
        program3.setIsActive(true);
        program3.setCreationDate(new Date());
        program3.status = "OPERATIONAL";
        program3.setIsHijacked(false);
        programRepo.save(program3);
        
        // Create Agents
        Agent agent1 = new Agent();
        agent1.setName("Agent Smith");
        agent1.setDescription("Main antagonist, a sentient program in the Matrix");
        agent1.setStrength(95.0);
        agent1.setIsActive(true);
        agent1.setCreationDate(new Date());
        agent1.status = "HUNTING"; // Bad practice: direct access to public field
        agentRepo.save(agent1);
        
        Agent agent2 = new Agent();
        agent2.setName("Agent Jones");
        agent2.setDescription("One of the three main Agents assigned to the Matrix");
        agent2.setStrength(80.0);
        agent2.setIsActive(true);
        agent2.setCreationDate(new Date());
        agent2.status = "HUNTING";
        agentRepo.save(agent2);
        
        // Bad practice: duplicated code
        Agent agent3 = new Agent();
        agent3.setName("Agent Brown");
        agent3.setDescription("One of the three main Agents assigned to the Matrix");
        agent3.setStrength(80.0);
        agent3.setIsActive(true);
        agent3.setCreationDate(new Date());
        agent3.status = "HUNTING";
        agentRepo.save(agent3);
        
        // Create Simulations
        Simulation simulation1 = new Simulation();
        simulation1.setName("Rescue Mission");
        simulation1.setDescription("A mission to rescue Morpheus from the Agents");
        simulation1.setDifficulty(90.0);
        simulation1.setIsActive(false);
        simulation1.setStartDate(new Date());
        simulation1.status = "NEW"; // Bad practice: direct access to public field
        simulationRepo.save(simulation1);
        
        // Bad practice: inefficient way to add programs and agents to simulation
        simulation1.addProgram(program1);
        simulation1.addProgram(program2);
        simulation1.addAgent(agent1);
        simulationRepo.save(simulation1);
        
        Simulation simulation2 = new Simulation();
        simulation2.setName("Training Program");
        simulation2.setDescription("A simulation for training new recruits");
        simulation2.setDifficulty(50.0);
        simulation2.setIsActive(true);
        simulation2.setStartDate(new Date());
        simulation2.status = "RUNNING";
        simulationRepo.save(simulation2);
        
        // Bad practice: duplicated code and inefficient way to add programs and agents to simulation
        simulation2.addProgram(program3);
        simulation2.addAgent(agent2);
        simulation2.addAgent(agent3);
        simulationRepo.save(simulation2);

        // Bad practice: print statement instead of proper logging
        System.out.println("Sample data loaded: " + 
                programRepo.count() + " programs, " + 
                agentRepo.count() + " agents, " + 
                simulationRepo.count() + " simulations");
    }
}