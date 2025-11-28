package com.slms.dto;

import com.slms.entity.Team;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TeamRequest {

    @NotBlank
    private String name;

    @NotNull
    private Long leagueId;

    private Long managerId;

    private Integer foundedYear;

    private String homeVenue;

    private String logo;

    private Team.TeamStatus status = Team.TeamStatus.ACTIVE;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getLeagueId() {
        return leagueId;
    }

    public void setLeagueId(Long leagueId) {
        this.leagueId = leagueId;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public Integer getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(Integer foundedYear) {
        this.foundedYear = foundedYear;
    }

    public String getHomeVenue() {
        return homeVenue;
    }

    public void setHomeVenue(String homeVenue) {
        this.homeVenue = homeVenue;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public Team.TeamStatus getStatus() {
        return status;
    }

    public void setStatus(Team.TeamStatus status) {
        this.status = status;
    }
}
