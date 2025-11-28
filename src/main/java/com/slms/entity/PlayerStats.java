package com.slms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "player_stats")
public class PlayerStats {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;
    
    private Integer goals = 0;
    
    private Integer assists = 0;
    
    @Column(name = "minutes_played")
    private Integer minutesPlayed = 0;
    
    private Integer shots = 0;
    
    @Column(name = "shots_on_target")
    private Integer shotsOnTarget = 0;
    
    private Integer passes = 0;
    
    @Column(name = "pass_accuracy")
    private Double passAccuracy = 0.0;
    
    private Integer tackles = 0;
    
    private Integer interceptions = 0;
    
    private Integer fouls = 0;
    
    @Column(name = "yellow_cards")
    private Integer yellowCards = 0;
    
    @Column(name = "red_cards")
    private Integer redCards = 0;
    
    private Double rating = 0.0; // Performance rating out of 10
    
    // Constructors
    public PlayerStats() {}
    
    public PlayerStats(Match match, Player player) {
        this.match = match;
        this.player = player;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    
    public Integer getGoals() { return goals; }
    public void setGoals(Integer goals) { this.goals = goals; }
    
    public Integer getAssists() { return assists; }
    public void setAssists(Integer assists) { this.assists = assists; }
    
    public Integer getMinutesPlayed() { return minutesPlayed; }
    public void setMinutesPlayed(Integer minutesPlayed) { this.minutesPlayed = minutesPlayed; }
    
    public Integer getShots() { return shots; }
    public void setShots(Integer shots) { this.shots = shots; }
    
    public Integer getShotsOnTarget() { return shotsOnTarget; }
    public void setShotsOnTarget(Integer shotsOnTarget) { this.shotsOnTarget = shotsOnTarget; }
    
    public Integer getPasses() { return passes; }
    public void setPasses(Integer passes) { this.passes = passes; }
    
    public Double getPassAccuracy() { return passAccuracy; }
    public void setPassAccuracy(Double passAccuracy) { this.passAccuracy = passAccuracy; }
    
    public Integer getTackles() { return tackles; }
    public void setTackles(Integer tackles) { this.tackles = tackles; }
    
    public Integer getInterceptions() { return interceptions; }
    public void setInterceptions(Integer interceptions) { this.interceptions = interceptions; }
    
    public Integer getFouls() { return fouls; }
    public void setFouls(Integer fouls) { this.fouls = fouls; }
    
    public Integer getYellowCards() { return yellowCards; }
    public void setYellowCards(Integer yellowCards) { this.yellowCards = yellowCards; }
    
    public Integer getRedCards() { return redCards; }
    public void setRedCards(Integer redCards) { this.redCards = redCards; }
    
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}