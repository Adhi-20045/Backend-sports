package com.slms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "match_events")
public class MatchEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private EventType eventType;
    
    private Integer minute;
    
    private String description;
    
    private LocalDateTime timestamp;
    
    // Constructors
    public MatchEvent() {
        this.timestamp = LocalDateTime.now();
    }
    
    public MatchEvent(Match match, Player player, EventType eventType, Integer minute, String description) {
        this();
        this.match = match;
        this.player = player;
        this.eventType = eventType;
        this.minute = minute;
        this.description = description;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    
    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    
    public Integer getMinute() { return minute; }
    public void setMinute(Integer minute) { this.minute = minute; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    // Enum
    public enum EventType {
        GOAL, ASSIST, YELLOW_CARD, RED_CARD, SUBSTITUTION, 
        CORNER_KICK, FREE_KICK, PENALTY, OFFSIDE, FOUL,
        MATCH_START, HALF_TIME, MATCH_END, INJURY
    }
}