## ADDED Requirements

### Requirement: Cube sessions
The API SHALL keep in-memory cube sessions that can be created, read, moved, reset and deleted.

#### Scenario: Apply moves
- **WHEN** a client posts the moves `R` and `R'` to a solved cube
- **THEN** the cube is solved and its move count is 2

#### Scenario: Unknown session
- **WHEN** a client resets a cube that does not exist
- **THEN** the API responds with status 404

### Requirement: Reproducible scrambles
The API SHALL scramble a cube starting from the solved state, using an optional length and seed.

#### Scenario: Seeded scramble
- **WHEN** a client requests two scrambles with the same length and seed
- **THEN** both return the same moves and state

### Requirement: Stateless transitions
The API SHALL apply moves to a client-provided state without creating a session, and reject invalid input.

#### Scenario: Invalid input
- **WHEN** the state is malformed or a move is unknown
- **THEN** the API responds with status 400
