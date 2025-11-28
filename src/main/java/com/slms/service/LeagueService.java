package com.slms.service;

import com.slms.entity.League;
import com.slms.repository.LeagueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LeagueService {

    @Autowired
    private LeagueRepository leagueRepository;

    public List<League> findAll() {
        return leagueRepository.findAll();
    }

    public Page<League> findAll(Pageable pageable) {
        return leagueRepository.findAll(pageable);
    }

    public Optional<League> findById(Long id) {
        return leagueRepository.findById(id);
    }

    public List<League> findByStatus(League.LeagueStatus status) {
        return leagueRepository.findByStatus(status);
    }

    public List<League> findBySportType(League.SportType sportType) {
        return leagueRepository.findBySportType(sportType);
    }

    public List<League> findBySeason(String season) {
        return leagueRepository.findBySeason(season);
    }

    public List<League> findCurrentLeagues() {
        return leagueRepository.findCurrentLeagues();
    }

    public List<League> findActiveLeagues() {
        return leagueRepository.findActiveLeaguesOrderByStartDate();
    }

    public League save(League league) {
        return leagueRepository.save(league);
    }

    public League create(String name, String description, League.SportType sportType, String season, 
                        LocalDate startDate, LocalDate endDate) {
        League league = new League(name, description, sportType, season);
        league.setStartDate(startDate);
        league.setEndDate(endDate);
        return save(league);
    }

    public League update(League league) {
        return leagueRepository.save(league);
    }

    public void deleteById(Long id) {
        leagueRepository.deleteById(id);
    }

    public List<League> searchLeagues(String keyword) {
        return leagueRepository.findByNameContainingOrDescriptionContaining(keyword);
    }

    public List<League> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return leagueRepository.findByDateRange(startDate, endDate);
    }

    public Long countBySportTypeAndStatus(League.SportType sportType, League.LeagueStatus status) {
        return leagueRepository.countBySportTypeAndStatus(sportType, status);
    }

    public void updateLeagueStatus(Long leagueId, League.LeagueStatus status) {
        Optional<League> leagueOpt = findById(leagueId);
        if (leagueOpt.isPresent()) {
            League league = leagueOpt.get();
            league.setStatus(status);
            leagueRepository.save(league);
        } else {
            throw new RuntimeException("League not found");
        }
    }

    public void startLeague(Long leagueId) {
        updateLeagueStatus(leagueId, League.LeagueStatus.ACTIVE);
    }

    public void endLeague(Long leagueId) {
        updateLeagueStatus(leagueId, League.LeagueStatus.COMPLETED);
    }

    public void suspendLeague(Long leagueId) {
        updateLeagueStatus(leagueId, League.LeagueStatus.SUSPENDED);
    }
}