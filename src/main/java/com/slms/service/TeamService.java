package com.slms.service;

import com.slms.entity.Team;
import com.slms.entity.League;
import com.slms.entity.User;
import com.slms.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    public List<Team> findAll() {
        return teamRepository.findAll();
    }

    public Page<Team> findAll(Pageable pageable) {
        return teamRepository.findAll(pageable);
    }

    public Optional<Team> findById(Long id) {
        return teamRepository.findById(id);
    }

    public List<Team> findByLeague(League league) {
        return teamRepository.findByLeague(league);
    }

    public List<Team> findByLeagueId(Long leagueId) {
        return teamRepository.findByLeagueId(leagueId);
    }

    public Optional<Team> findByManager(User manager) {
        return teamRepository.findByManager(manager);
    }

    public Optional<Team> findByManagerId(Long managerId) {
        return teamRepository.findByManagerId(managerId);
    }

    public List<Team> findByStatus(Team.TeamStatus status) {
        return teamRepository.findByStatus(status);
    }

    public List<Team> findByLeagueIdAndStatus(Long leagueId, Team.TeamStatus status) {
        return teamRepository.findByLeagueIdAndStatus(leagueId, status);
    }

    public Team save(Team team) {
        return teamRepository.save(team);
    }

    public Team create(String name, League league, User manager) {
        if (teamRepository.existsByNameAndLeague(name, league)) {
            throw new RuntimeException("Team name already exists in this league");
        }
        
        Team team = new Team(name, league, manager);
        return save(team);
    }

    public Team update(Team team) {
        return teamRepository.save(team);
    }

    public void deleteById(Long id) {
        teamRepository.deleteById(id);
    }

    public List<Team> searchTeams(String keyword) {
        return teamRepository.findByNameContaining(keyword);
    }

    public Long countByLeague(Long leagueId) {
        return teamRepository.countByLeagueId(leagueId);
    }

    public Optional<Team> findTeamByPlayerId(Long userId) {
        return teamRepository.findByPlayerId(userId);
    }

    public void updateTeamStatus(Long teamId, Team.TeamStatus status) {
        Optional<Team> teamOpt = findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            team.setStatus(status);
            teamRepository.save(team);
        } else {
            throw new RuntimeException("Team not found");
        }
    }

    public void assignManager(Long teamId, User manager) {
        Optional<Team> teamOpt = findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            team.setManager(manager);
            teamRepository.save(team);
        } else {
            throw new RuntimeException("Team not found");
        }
    }

    public boolean existsByNameAndLeague(String name, League league) {
        return teamRepository.existsByNameAndLeague(name, league);
    }

    public void activateTeam(Long teamId) {
        updateTeamStatus(teamId, Team.TeamStatus.ACTIVE);
    }

    public void suspendTeam(Long teamId) {
        updateTeamStatus(teamId, Team.TeamStatus.SUSPENDED);
    }

    public void disbandTeam(Long teamId) {
        updateTeamStatus(teamId, Team.TeamStatus.DISBANDED);
    }
}