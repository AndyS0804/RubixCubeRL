package com.rubixcube.api;

import com.rubixcube.cube.Cube;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.UnaryOperator;

/** In-memory sessions; the least recently used one is evicted when full. */
@Component
class CubeStore {

    private static final int MAX_SESSIONS = 10_000;

    record Session(Cube cube, int moveCount) {
    }

    private final Map<String, Session> sessions = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Session> eldest) {
            return size() > MAX_SESSIONS;
        }
    };

    synchronized Map.Entry<String, Session> create() {
        String id = UUID.randomUUID().toString();
        Session session = new Session(Cube.SOLVED, 0);
        sessions.put(id, session);
        return Map.entry(id, session);
    }

    synchronized Session get(String id) {
        Session session = sessions.get(id);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "unknown cube: " + id);
        }
        return session;
    }

    synchronized Session update(String id, UnaryOperator<Session> change) {
        Session session = change.apply(get(id));
        sessions.put(id, session);
        return session;
    }

    synchronized void delete(String id) {
        sessions.remove(id);
    }
}
