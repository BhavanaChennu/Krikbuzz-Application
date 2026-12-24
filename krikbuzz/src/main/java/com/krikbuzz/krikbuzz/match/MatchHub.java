package com.krikbuzz.krikbuzz.match;


import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class MatchHub extends TextWebSocketHandler {
    private record Client(String matchId, BlockingQueue<String> queue, Thread sender) {}

    private final Map<String, Client> clients = new HashMap<>();
    private final BallRepository repo;
    private final JsonMapper json;

    public MatchHub(BallRepository repo, JsonMapper json) {
        this.repo = repo;
        this.json = json;
    }

    @Override
    public synchronized void afterConnectionEstablished(WebSocketSession session) {
        var params = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();
        String matchId = Objects.requireNonNullElse(params.getFirst("matchId"), "demo");
        long since = Long.parseLong(Objects.requireNonNullElse(params.getFirst("since"), "0"));

        var queue = new LinkedBlockingQueue<String>();
        for (Ball b : repo.findByMatchIdAndSeqGreaterThanOrderBySeq(matchId, since))
            queue.add(json.writeValueAsString(b));   // missed balls go first

        Thread sender = Thread.startVirtualThread(() -> {
            try {
                while (session.isOpen()) session.sendMessage(new TextMessage(queue.take()));
            } catch (Exception e) {
                try { session.close(); } catch (IOException ignored) {}
            }
        });
        clients.put(session.getId(), new Client(matchId, queue, sender));
    }

    public synchronized void publish(Ball ball) {
        repo.save(ball);
        String message = json.writeValueAsString(ball);
        for (Client c : clients.values())
            if (c.matchId().equals(ball.matchId)) c.queue().add(message);
    }

    public synchronized void broadcast(String matchId, Object data) {
        String message = json.writeValueAsString(data);
        for (Client c : clients.values())
            if (c.matchId().equals(matchId)) c.queue().add(message);
    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Client c = clients.remove(session.getId());
        if (c != null) c.sender().interrupt();
    }
}