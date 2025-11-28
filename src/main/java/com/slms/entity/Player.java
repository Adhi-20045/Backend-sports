package com.slms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "players")
public class Player {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;
    
    @Min(1) @Max(99)
    @Column(name = "jersey_number")
    private Integer jerseyNumber;
    
    private String position;
    
    private Double height; // in centimeters
    
    private Double weight; // in kilograms
    
    @Column(name = "joining_date")
    private LocalDate joiningDate;
    
    @Enumerated(EnumType.STRING)
    private PlayerStatus status = PlayerStatus.ACTIVE;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Statistics fields
    @Column(name = "total_matches")
    private Integer totalMatches = 0;
    
    @Column(name = "total_goals")
    private Integer totalGoals = 0;
    
    @Column(name = "total_assists")
    private Integer totalAssists = 0;
    
    @Column(name = "total_minutes")
    private Integer totalMinutes = 0;
    
    // Constructors
    public Player() {
        this.createdAt = LocalDateTime.now();
        this.joiningDate = LocalDate.now();
    }
    
    public Player(User user, Team team, Integer jerseyNumber, String position) {
        this();
        this.user = user;
        this.team = team;
        this.jerseyNumber = jerseyNumber;
        this.position = position;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    
    public Integer getJerseyNumber() { return jerseyNumber; }
    public void setJerseyNumber(Integer jerseyNumber) { this.jerseyNumber = jerseyNumber; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
    
    public PlayerStatus getStatus() { return status; }
    public void setStatus(PlayerStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public Integer getTotalMatches() { return totalMatches; }
    public void setTotalMatches(Integer totalMatches) { this.totalMatches = totalMatches; }
    
    public Integer getTotalGoals() { return totalGoals; }
    public void setTotalGoals(Integer totalGoals) { this.totalGoals = totalGoals; }
    
    public Integer getTotalAssists() { return totalAssists; }
    public void setTotalAssists(Integer totalAssists) { this.totalAssists = totalAssists; }
    
    public Integer getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(Integer totalMinutes) { this.totalMinutes = totalMinutes; }
    
    // Enum
    public enum PlayerStatus {
        ACTIVE, INJURED, SUSPENDED, TRANSFERRED, RETIRED
    }
}