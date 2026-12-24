package com.krikbuzz.krikbuzz.match;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String matchId;
    public String name;
    @Column(length = 200)
    public String text;
    public String getType() { return "chat"; }
}
