# RubixCubeRL

3x3 Rubik's cube: web visualization (Vite + TypeScript + Three.js) and a REST API (Java 21, Spring Boot, Maven)
that applies the moves. Goal: train an RL model to solve it.

## Running

Requirements: JDK 21, Maven, Node 22.

```bash
cd backend && mvn spring-boot:run          # http://127.0.0.1:8081
cd frontend && npm install && npm run dev  # http://localhost:5173
```

Tests and build: `mvn package` in `backend/`, `npm run build` in `frontend/`.

## API

| Method | Path | Body | Effect |
|---|---|---|---|
| GET | `/api/moves` | | The 18 moves (the index is the RL action) |
| POST | `/api/cubes` | | Creates a solved cube |
| GET | `/api/cubes/{id}` | | Current state |
| POST | `/api/cubes/{id}/moves` | `{"moves":["R","U'"]}` | Applies moves |
| POST | `/api/cubes/{id}/scramble` | `{"length":20,"seed":42}` (optional) | Scrambles, starting from a solved cube |
| POST | `/api/cubes/{id}/reset` | | Restores the solved state |
| DELETE | `/api/cubes/{id}` | | Deletes the session |
| POST | `/api/apply` | `{"state":"UUU…","moves":["F2"]}` | Stateless transition |

`state` contains 54 facelets, 9 per face in the order `U R F D L B`, each face read row by row as seen from
outside (Kociemba notation). Each letter stands for the color of the face with the same name.

Sessions are kept in memory (10,000 at most, the least recently used one is evicted).
`/api/apply` checks the number of facelets per color, not that the state is actually reachable.
