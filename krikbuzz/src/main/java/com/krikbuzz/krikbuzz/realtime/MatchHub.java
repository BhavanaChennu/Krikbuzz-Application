package com.krikbuzz.krikbuzz.realtime;

import com.krikbuzz.krikbuzz.match.Ball;
import com.krikbuzz.krikbuzz.match.BallRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class MatchHub extends TextWebSocketHandler {
    private record Msg(long seq, String text) {}
    private record Client(String matchId, BlockingQueue<Msg> queue, Thread sender) {}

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
        var queue = new LinkedBlockingQueue<Msg>();

        // each client loads its missed balls on its own thread, so others never wait
        Thread sender = Thread.ofVirtual().unstarted(() -> {
            try {
                long sent = 0;
                for (Ball b : repo.findByMatchIdAndSeqGreaterThanOrderBySeq(matchId, since)) {
                    session.sendMessage(new TextMessage(json.writeValueAsString(b)));
                    sent = b.seq;
                }
                while (session.isOpen()) {
                    Msg m = queue.take();
                    // -1 means chat; skip balls already sent during replay
                    if (m.seq() < 0 || m.seq() > sent) session.sendMessage(new TextMessage(m.text()));
                }
            } catch (Exception e) {
                try { session.close(); } catch (IOException ignored) {}
            }
        });

        clients.put(session.getId(), new Client(matchId, queue, sender));
        sender.start();
    }

    public synchronized void publish(Ball ball) {
        repo.save(ball);
        send(ball.matchId, new Msg(ball.seq, json.writeValueAsString(ball)));
    }

    public synchronized void broadcast(String matchId, Object data) {
        send(matchId, new Msg(-1, json.writeValueAsString(data)));
    }

    private void send(String matchId, Msg message) {
        for (Client c : clients.values())
            if (c.matchId().equals(matchId)) c.queue().add(message);
    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Client c = clients.remove(session.getId());
        if (c != null) c.sender().interrupt();
    }
}