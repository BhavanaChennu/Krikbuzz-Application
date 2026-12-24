package com.krikbuzz.krikbuzz.match;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "balls", uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "seq"}))
public class Ball {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String matchId;
    public long seq;
    public int innings;
    @JsonProperty("over")
    public int overNo;          // "over" is a reserved word in the database
    public int ball;
    public int runs;            // runs hit by the batter
    public int extraRuns;
    public String extra;        // "wide", "noball" or null
    public boolean wicket;
    public String batter;
    public String bowler;
    @Column(length = 300)
    public String commentary;

    public String getType() {
        return "ball";
    }
}