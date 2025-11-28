package com.slms.service;

import com.slms.entity.Match;
import com.slms.entity.League;
import com.slms.entity.Team;
import com.slms.entity.Venue;
import com.slms.repository.MatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MatchService {

    @Autowired
    private MatchRepository matchRepository;

    public List<Match> findAll() {
        return matchRepository.findAll();
    }

    public Page<Match> findAll(Pageable pageable) {
        return matchRepository.findAll(pageable);
    }

    public Optional<Match> findById(Long id) {
        return matchRepository.findById(id);
    }

    public List<Match> findByLeague(League league) {
        return matchRepository.findByLeague(league);
    }

    public List<Match> findByLeagueId(Long leagueId) {
        return matchRepository.findByLeagueId(leagueId);
    }

    public List<Match> findByStatus(Match.MatchStatus status) {
        return matchRepository.findByStatus(status);
    }

    public List<Match> findByTeam(Team team) {
        return matchRepository.findByTeam(team);
    }

    public List<Match> findByTeamId(Long teamId) {
        return matchRepository.findByTeamId(teamId);
    }

    public List<Match> findUpcomingMatches() {
        return matchRepository.findUpcomingMatches();
    }

    public List<Match> findLiveMatches() {
        return matchRepository.findLiveMatches();
    }

    public List<Match> findUpcomingMatchesByTeam(Long teamId) {
        return matchRepository.findUpcomingMatchesByTeam(teamId);
    }

    public List<Match> findCompletedMatchesByTeam(Long teamId) {
        return matchRepository.findCompletedMatchesByTeam(teamId);
    }

    public Match save(Match match) {
        return matchRepository.save(match);
    }

    public Match create(League league, Team homeTeam, Team awayTeam, Venue venue, LocalDateTime matchDate) {
        Match match = new Match(league, homeTeam, awayTeam, venue, matchDate);
        return save(match);
    }

    public Match update(Match match) {
        return matchRepository.save(match);
    }

    public void deleteById(Long id) {
        matchRepository.deleteById(id);
    }

    public void updateMatchStatus(Long matchId, Match.MatchStatus status) {
        Optional<Match> matchOpt = findById(matchId);
        if (matchOpt.isPresent()) {
            Match match = matchOpt.get();
            match.setStatus(status);
            
            if (status == Match.MatchStatus.LIVE && match.getStartTime() == null) {
                match.setStartTime(LocalDateTime.now());
            } else if (status == Match.MatchStatus.FULL_TIME && match.getEndTime() == null) {
                match.setEndTime(LocalDateTime.now());
            }
            
            matchRepository.save(match);
        } else {
            throw new RuntimeException("Match not found");
        }
    }

    public void startMatch(Long matchId) {
        updateMatchStatus(matchId, Match.MatchStatus.LIVE);
    }

    public void endMatch(Long matchId) {
        updateMatchStatus(matchId, Match.MatchStatus.FULL_TIME);
    }

    public void suspendMatch(Long matchId) {
        updateMatchStatus(matchId, Match.MatchStatus.SUSPENDED);
    }

    public void postponeMatch(Long matchId) {
        updateMatchStatus(matchId, Match.MatchStatus.POSTPONED);
    }

    public void updateScore(Long matchId, Integer homeScore, Integer awayScore) {
        Optional<Match> matchOpt = findById(matchId);
        if (matchOpt.isPresent()) {
            Match match = matchOpt.get();
            match.setHomeScore(homeScore);
            match.setAwayScore(awayScore);
            matchRepository.save(match);
        } else {
            throw new RuntimeException("Match not found");
        }
    }

    public List<Match> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return matchRepository.findByMatchDateBetween(startDate, endDate);
    }

    public Long countCompletedMatchesByLeague(Long leagueId) {
        return matchRepository.countCompletedMatchesByLeague(leagueId);
    }
}