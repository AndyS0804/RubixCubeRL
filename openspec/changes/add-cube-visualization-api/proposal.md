## Why

A reinforcement learning model for solving the 3x3 Rubik's cube needs a cube environment and a way to watch it.
This change provides both; the model itself comes later.

## What Changes

- Java (Maven, Spring Boot) REST API that owns the cube state and applies every move.
- Vite + TypeScript web page showing an animated 3D cube driven by that API.

## Capabilities

### New Capabilities

- `cube-api`: cube sessions, moves, scrambles and stateless transitions over REST.
- `cube-visualization`: 3D display and manual control of a cube.

### Modified Capabilities

None.

## Impact

New `backend/` and `frontend/` folders. The API has no authentication and only listens on `127.0.0.1`.
This proposal was written after the initial implementation, to record it.
