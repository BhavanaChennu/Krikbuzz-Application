package com.krikbuzz.krikbuzz.prediction;


import jakarta.persistence.*;

@Entity
@Table(name = "predictions", uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "match_id", "innings", "over_no"}))
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long userId;
    public String matchId;
    public int innings;
    public int overNo;
    public String bucket;
    public Integer points;
}