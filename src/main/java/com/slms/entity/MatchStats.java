package com.slms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "match_stats")
public class MatchStats {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;
    
    private Integer goals = 0;
    
    private Integer shots = 0;
    
    @Column(name = "shots_on_target")
    private Integer shotsOnTarget = 0;
    
    private Double possession = 0.0; // percentage
    
    private Integer passes = 0;
    
    @Column(name = "pass_accuracy")
    private Double passAccuracy = 0.0; // percentage
    
    private Integer fouls = 0;
    
    private Integer corners = 0;
    
    private Integer offsides = 0;
    
    @Column(name = "yellow_cards")
    private Integer yellowCards = 0;
    
    @Column(name = "red_cards")
    private Integer redCards = 0;
    
    private Integer saves = 0;
    
    // Constructors
    public MatchStats() {}
    
    public MatchStats(Match match, Team team) {
        this.match = match;
        this.team = team;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    
    public Integer getGoals() { return goals; }
    public void setGoals(Integer goals) { this.goals = goals; }
    
    public Integer getShots() { return shots; }
    public void setShots(Integer shots) { this.shots = shots; }
    
    public Integer getShotsOnTarget() { return shotsOnTarget; }
    public void setShotsOnTarget(Integer shotsOnTarget) { this.shotsOnTarget = shotsOnTarget; }
    
    public Double getPossession() { return possession; }
    public void setPossession(Double possession) { this.possession = possession; }
    
    public Integer getPasses() { return passes; }
    public void setPasses(Integer passes) { this.passes = passes; }
    
    public Double getPassAccuracy() { return passAccuracy; }
    public void setPassAccuracy(Double passAccuracy) { this.passAccuracy = passAccuracy; }
    
    public Integer getFouls() { return fouls; }
    public void setFouls(Integer fouls) { this.fouls = fouls; }
    
    public Integer getCorners() { return corners; }
    public void setCorners(Integer corners) { this.corners = corners; }
    
    public Integer getOffsides() { return offsides; }
    public void setOffsides(Integer offsides) { this.offsides = offsides; }
    
    public Integer getYellowCards() { return yellowCards; }
    public void setYellowCards(Integer yellowCards) { this.yellowCards = yellowCards; }
    
    public Integer getRedCards() { return redCards; }
    public void setRedCards(Integer redCards) { this.redCards = redCards; }
    
    public Integer getSaves() { return saves; }
    public void setSaves(Integer saves) { this.saves = saves; }
}