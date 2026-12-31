package com.rubixcube;

import com.jayway.jsonpath.JsonPath;
import com.rubixcube.cube.Cube;
import com.rubixcube.cube.Move;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CubeApiTest {

    @Autowired
    MockMvc mvc;

    private static Cube repeat(String sequence, int times) {
        List<Move> moves = Move.parseAll(List.of(sequence.split(" ")));
        Cube cube = Cube.SOLVED;
        for (int i = 0; i < times; i++) {
            cube = cube.apply(moves);
        }
        return cube;
    }

    @Test
    void movesFollowStandardNotation() {
        // F brings the left stickers on top; U sends the right face to the front.
        assertEquals("UUUUUULLL", repeat("F", 1).state().substring(0, 9));
        assertEquals("RRRFFFFFF", repeat("U", 1).state().substring(18, 27));
        // Known orders of these sequences.
        assertTrue(repeat("R U R' U'", 6).isSolved());
        assertFalse(repeat("R U", 35).isSolved());
        assertTrue(repeat("R U", 105).isSolved());
    }

    @Test
    void everyMoveIsUndoneByItsInverse() {
        Cube start = Cube.SOLVED.apply(Cube.randomMoves(30, new Random(1)));
        for (Move move : Move.values()) {
            String n = move.notation();
            String inverse = n.endsWith("2") ? n : n.endsWith("'") ? n.substring(0, 1) : n + "'";
            assertEquals(start, start.apply(move).apply(Move.parse(inverse)), n);
        }
    }

    @Test
    void sessionScrambleAndMoves() throws Exception {
        String body = mvc.perform(post("/api/cubes"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = "/api/cubes/" + JsonPath.<String>read(body, "$.id");

        mvc.perform(post(url + "/scramble").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"length\":1,\"seed\":3}"))
                .andExpect(jsonPath("$.solved").value(false))
                .andExpect(jsonPath("$.moves.length()").value(1));
        mvc.perform(post(url + "/reset")).andExpect(jsonPath("$.solved").value(true));
        mvc.perform(post(url + "/moves").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"moves\":[\"R\",\"R'\"]}"))
                .andExpect(jsonPath("$.solved").value(true))
                .andExpect(jsonPath("$.moveCount").value(2));
    }

    @Test
    void rejectsBadInput() throws Exception {
        mvc.perform(post("/api/apply").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"state\":\"UUU\",\"moves\":[]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/apply").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"state\":\"" + Cube.SOLVED.state() + "\",\"moves\":[\"X\"]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/cubes/nope/reset")).andExpect(status().isNotFound());
    }
}
