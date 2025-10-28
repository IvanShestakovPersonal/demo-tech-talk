# The Matrix API - Poorly Designed REST API

This project demonstrates a poorly designed REST API based on the Matrix movie universe, with various anti-patterns and bad practices. It serves as an educational example of what **not** to do when designing and implementing a REST API.

## Domain Model

The application implements the concept of the Matrix with the following entities:

- **Programs**: User entities (characters) like Neo, Trinity, and Morpheus
- **Agents**: Hostile entities that can hijack programs (like Agent Smith)
- **Simulations**: Missions/scenarios where programs and agents interact

## Running the Application

1. Clone the repository
2. Run `./gradlew bootRun`
3. Access the API at `http://localhost:8080/api`
4. Access the H2 console at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`, Username: `sa`, Password: `password`)

## API Endpoints

### Program Endpoints
- `GET /api/programs/getAllPrograms` - Get all programs
- `GET /api/programs/{id}` - Get program by ID
- `POST /api/programs/findActivePrograms` - Find active programs with power greater than specified
- `POST /api/programs/save` - Save a new program
- `GET /api/programs/delete/{id}` - Delete a program (not fully implemented)
- `GET /api/programs/stats` - Get statistics about programs
- `POST /api/programs/process` - Process programs based on action parameter
- `GET /api/programs/toggleHijack/{id}` - Toggle the hijack status of a program

### Agent Endpoints
- `GET /api/agents/getAllAgents` - Get all agents
- `GET /api/agents/{id}` - Get agent by ID
- `POST /api/agents/findActiveAgents` - Find active agents with strength greater than specified
- `POST /api/agents/save` - Save a new agent
- `GET /api/agents/delete/{id}` - Delete an agent (not fully implemented)
- `GET /api/agents/stats` - Get statistics about agents
- `POST /api/agents/process` - Process agents based on action parameter
- `POST /api/agents/hijack` - Make an agent hijack a program
- `GET /api/agents/hijackedPrograms` - Get all programs hijacked by agents

### Simulation Endpoints
- `GET /api/simulations/getAllSimulations` - Get all simulations
- `GET /api/simulations/{id}` - Get simulation by ID
- `POST /api/simulations/findActiveSimulations` - Find active simulations with difficulty greater than specified
- `POST /api/simulations/save` - Save a new simulation
- `GET /api/simulations/delete/{id}` - Delete a simulation (not fully implemented)
- `GET /api/simulations/stats` - Get statistics about simulations
- `POST /api/simulations/process` - Process simulations based on action parameter
- `POST /api/simulations/addProgram` - Add a program to a simulation
- `POST /api/simulations/addAgent` - Add an agent to a simulation
- `GET /api/simulations/run/{id}` - Run a simulation
- `GET /api/simulations/stop/{id}` - Stop a simulation

## Bad Practices Demonstrated

### Entity Layer
- Poor naming conventions
- Abbreviated column names (`nm`, `desc`, `pwr`, `str`, `diff`, `dt`)
- Public fields violating encapsulation
- Business logic in entity classes
- Using outdated `Date` instead of modern `LocalDateTime`
- Using comma-separated strings instead of proper relationships

### Repository Layer
- Inefficient queries fetching all records
- Inconsistent naming
- Overly complex queries when Spring Data JPA could handle it automatically
- Using native queries unnecessarily
- Mixing concerns by implementing business logic in repository
- Inefficient queries using LIKE with concatenation

### Service Layer
- Field injection instead of constructor injection
- No transaction management
- Business logic mixed with data access
- Direct manipulation of entity state
- Saving entities inside loops (inefficient)
- Duplicated code across methods
- Overly complex methods with multiple responsibilities
- Exception swallowing
- Inefficient implementations
- Poor error handling

### Controller Layer
- Field injection instead of constructor injection
- Inconsistent endpoint naming
- Directly returning domain objects instead of DTOs
- No proper error handling
- Using POST for retrieval operations
- Using request body parameters when query parameters would be more appropriate
- Inconsistent URL patterns
- No input validation
- Inconsistent response structures
- Using GET for operations that modify state
- Incomplete implementation of operations
- Manual mapping instead of using proper DTOs
- Endpoints doing too many things with complex conditional logic
- Returning 200 OK for error conditions
- Generic exception handler that catches everything
- No logging

## How to Improve

This application could be improved by:

1. **Using meaningful names** for classes, methods, and variables
2. **Implementing proper layering** with clear separation of concerns
3. **Using DTOs** to transfer data between layers
4. **Implementing proper error handling** with specific exceptions
5. **Using constructor injection** instead of field injection
6. **Adding proper validation** for input data
7. **Following REST conventions** for endpoint naming and HTTP methods
8. **Implementing proper transaction management**
9. **Avoiding duplicated code** by extracting common functionality
10. **Using proper logging** instead of System.out.println
11. **Adding comprehensive documentation** with Swagger/OpenAPI
12. **Implementing pagination** for endpoints that return collections
13. **Using modern Java features** like Optional, Stream API, etc.
14. **Adding proper unit and integration tests**
15. **Using proper JPA relationships** instead of comma-separated strings

## Purpose

This application is intentionally designed poorly to demonstrate common anti-patterns and bad practices in REST API design. It serves as a learning tool for developers to recognize and avoid these patterns in their own code.
