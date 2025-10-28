package com.leverx.demotechtalk;

import com.leverx.demotechtalk.data.Program;
import com.leverx.demotechtalk.data.Agent;
import com.leverx.demotechtalk.data.Simulation;
import com.leverx.demotechtalk.repo.ProgramRepo;
import com.leverx.demotechtalk.repo.AgentRepo;
import com.leverx.demotechtalk.repo.SimulationRepo;
import com.leverx.demotechtalk.service.ProgramService;
import com.leverx.demotechtalk.service.AgentService;
import com.leverx.demotechtalk.service.SimulationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoTechTalkApplicationTests {

	@LocalServerPort
	private int port;

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private ProgramService programService;

	@Autowired
	private AgentService agentService;

	@Autowired
	private SimulationService simulationService;

	@Autowired
	private ProgramRepo programRepo;

	@Autowired
	private AgentRepo agentRepo;

	@Autowired
	private SimulationRepo simulationRepo;

	@Test
	void contextLoads() {
		// Basic test to ensure the application context loads
	}

	@Test
	void testCreateAndRetrieveProgram() {
		// Create a test program
		Program testProgram = new Program();
		testProgram.setName("Test Program");
		testProgram.setDescription("Test Description");
		testProgram.setPower(500.0);
		testProgram.setIsActive(true);
		testProgram.setCreationDate(new Date());
		testProgram.setIsHijacked(false);

		// Save the program using the service
		Program savedProgram = programService.saveProgram(testProgram);
		assertThat(savedProgram.getId()).isNotNull();

		// Retrieve the program using the REST API
		ResponseEntity<Program> response = restTemplate.getForEntity(
				"http://localhost:" + port + "/api/programs/" + savedProgram.getId(),
				Program.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getName()).isEqualTo("Test Program");
	}

	@Test
	void testFindActivePrograms() {
		// Create a map for the request body
		Map<String, Double> requestBody = new HashMap<>();
		requestBody.put("minPower", 50.0);

		// Call the API
		ResponseEntity<List> response = restTemplate.postForEntity(
				"http://localhost:" + port + "/api/programs/findActivePrograms",
				requestBody,
				List.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		// We can't check the exact size because it depends on the data in the database
		// but we can check that it's a list
		assertThat(response.getBody()).isInstanceOf(List.class);
	}

	@Test
	void testGetProgramStats() {
		// Call the API
		ResponseEntity<Map> response = restTemplate.getForEntity(
				"http://localhost:" + port + "/api/programs/stats",
				Map.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().containsKey("statistics")).isTrue();
		assertThat(response.getBody().containsKey("timestamp")).isTrue();
	}

	@Test
	void testCreateAndRetrieveAgent() {
		// Create a test agent
		Agent testAgent = new Agent();
		testAgent.setName("Test Agent");
		testAgent.setDescription("Test Description");
		testAgent.setStrength(500.0);
		testAgent.setIsActive(true);
		testAgent.setCreationDate(new Date());

		// Save the agent using the service
		Agent savedAgent = agentService.saveAgent(testAgent);
		assertThat(savedAgent.getId()).isNotNull();

		// Retrieve the agent using the REST API
		ResponseEntity<Agent> response = restTemplate.getForEntity(
				"http://localhost:" + port + "/api/agents/" + savedAgent.getId(),
				Agent.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getName()).isEqualTo("Test Agent");
	}

	@Test
	void testCreateAndRetrieveSimulation() {
		// Create a test simulation
		Simulation testSimulation = new Simulation();
		testSimulation.setName("Test Simulation");
		testSimulation.setDescription("Test Description");
		testSimulation.setDifficulty(75.0);
		testSimulation.setIsActive(false);
		testSimulation.setStartDate(new Date());

		// Save the simulation using the service
		Simulation savedSimulation = simulationService.saveSimulation(testSimulation);
		assertThat(savedSimulation.getId()).isNotNull();

		// Retrieve the simulation using the REST API
		ResponseEntity<Simulation> response = restTemplate.getForEntity(
				"http://localhost:" + port + "/api/simulations/" + savedSimulation.getId(),
				Simulation.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getName()).isEqualTo("Test Simulation");
	}

	@Test
	void testHijackProgram() {
		// Create a test program
		Program testProgram = new Program();
		testProgram.setName("Victim Program");
		testProgram.setDescription("A program to be hijacked");
		testProgram.setPower(50.0);
		testProgram.setIsActive(true);
		testProgram.setCreationDate(new Date());
		testProgram.setIsHijacked(false);
		Program savedProgram = programService.saveProgram(testProgram);

		// Create a test agent
		Agent testAgent = new Agent();
		testAgent.setName("Hijacker Agent");
		testAgent.setDescription("An agent that will hijack a program");
		testAgent.setStrength(100.0);
		testAgent.setIsActive(true);
		testAgent.setCreationDate(new Date());
		Agent savedAgent = agentService.saveAgent(testAgent);

		// Create a map for the request body
		Map<String, Long> requestBody = new HashMap<>();
		requestBody.put("agentId", savedAgent.getId());
		requestBody.put("programId", savedProgram.getId());

		// Call the API to hijack the program
		ResponseEntity<String> response = restTemplate.postForEntity(
				"http://localhost:" + port + "/api/agents/hijack",
				requestBody,
				String.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();

		// Verify the program is now hijacked
		Program hijackedProgram = programService.getProgramById(savedProgram.getId());
		assertThat(hijackedProgram.getIsHijacked()).isTrue();
		assertThat(hijackedProgram.status).isEqualTo("HIJACKED");
	}

	@Test
	void testRunSimulation() {
		// Create a test simulation
		Simulation testSimulation = new Simulation();
		testSimulation.setName("Test Run Simulation");
		testSimulation.setDescription("A simulation to be run");
		testSimulation.setDifficulty(60.0);
		testSimulation.setIsActive(false);
		testSimulation.setStartDate(new Date());
		Simulation savedSimulation = simulationService.saveSimulation(testSimulation);

		// Call the API to run the simulation
		ResponseEntity<String> response = restTemplate.getForEntity(
				"http://localhost:" + port + "/api/simulations/run/" + savedSimulation.getId(),
				String.class);

		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();

		// Verify the simulation is now running
		Simulation runningSimulation = simulationService.getSimulationById(savedSimulation.getId());
		assertThat(runningSimulation.getIsActive()).isTrue();
		assertThat(runningSimulation.status).isEqualTo("RUNNING");
	}
}
