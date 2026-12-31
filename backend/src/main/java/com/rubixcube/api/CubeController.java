package com.rubixcube.api;

import com.rubixcube.api.CubeStore.Session;
import com.rubixcube.cube.Cube;
import com.rubixcube.cube.Move;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/api")
class CubeController {

    private static final int MAX_MOVES = 1000;
    private static final int DEFAULT_SCRAMBLE = 20;

    record MovesRequest(List<String> moves) {
    }

    record ApplyRequest(String state, List<String> moves) {
    }

    record ScrambleRequest(Integer length, Long seed) {
    }

    record CubeResponse(String id, String state, boolean solved, int moveCount) {
        CubeResponse(String id, Session session) {
            this(id, session.cube().state(), session.cube().isSolved(), session.moveCount());
        }
    }

    record ScrambleResponse(String id, String state, boolean solved, int moveCount, List<String> moves) {
    }

    record StateResponse(String state, boolean solved) {
    }

    record ErrorResponse(String error) {
    }

    private final CubeStore store;

    CubeController(CubeStore store) {
        this.store = store;
    }

    @GetMapping("/moves")
    List<String> moves() {
        return Move.allNotations();
    }

    @PostMapping("/cubes")
    @ResponseStatus(HttpStatus.CREATED)
    CubeResponse create() {
        var entry = store.create();
        return new CubeResponse(entry.getKey(), entry.getValue());
    }

    @GetMapping("/cubes/{id}")
    CubeResponse get(@PathVariable String id) {
        return new CubeResponse(id, store.get(id));
    }

    @PostMapping("/cubes/{id}/moves")
    CubeResponse move(@PathVariable String id, @RequestBody MovesRequest request) {
        List<Move> moves = parse(request.moves());
        Session session = store.update(id,
                s -> new Session(s.cube().apply(moves), s.moveCount() + moves.size()));
        return new CubeResponse(id, session);
    }

    /** Starts from a solved cube; a seed makes the scramble reproducible. */
    @PostMapping("/cubes/{id}/scramble")
    ScrambleResponse scramble(@PathVariable String id, @RequestBody(required = false) ScrambleRequest request) {
        int length = request == null || request.length() == null ? DEFAULT_SCRAMBLE : request.length();
        if (length < 0 || length > MAX_MOVES) {
            throw new IllegalArgumentException("length must be between 0 and " + MAX_MOVES);
        }
        Random random = request == null || request.seed() == null ? new Random() : new Random(request.seed());
        List<Move> moves = Cube.randomMoves(length, random);
        Session session = store.update(id, s -> new Session(Cube.SOLVED.apply(moves), 0));
        return new ScrambleResponse(id, session.cube().state(), session.cube().isSolved(),
                session.moveCount(), Move.notations(moves));
    }

    @PostMapping("/cubes/{id}/reset")
    CubeResponse reset(@PathVariable String id) {
        return new CubeResponse(id, store.update(id, s -> new Session(Cube.SOLVED, 0)));
    }

    @DeleteMapping("/cubes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id) {
        store.delete(id);
    }

    /** Stateless transition, handy to explore the search tree during training. */
    @PostMapping("/apply")
    StateResponse apply(@RequestBody ApplyRequest request) {
        Cube cube = new Cube(request.state()).apply(parse(request.moves()));
        return new StateResponse(cube.state(), cube.isSolved());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse badRequest(IllegalArgumentException e) {
        return new ErrorResponse(e.getMessage());
    }

    private static List<Move> parse(List<String> moves) {
        if (moves == null || moves.size() > MAX_MOVES) {
            throw new IllegalArgumentException("moves must be a list of at most " + MAX_MOVES + " moves");
        }
        return Move.parseAll(moves);
    }
}
