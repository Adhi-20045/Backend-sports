package com.slms.repository;

import com.slms.entity.Match;
import com.slms.entity.League;
import com.slms.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    
    List<Match> findByLeague(League league);
    
    List<Match> findByLeagueId(Long leagueId);
    
    List<Match> findByStatus(Match.MatchStatus status);
    
    @Query("SELECT m FROM Match m WHERE m.homeTeam = :team OR m.awayTeam = :team")
    List<Match> findByTeam(@Param("team") Team team);
    
    @Query("SELECT m FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId)")
    List<Match> findByTeamId(@Param("teamId") Long teamId);
    
    @Query("SELECT m FROM Match m WHERE m.matchDate >= :startDate AND m.matchDate <= :endDate")
    List<Match> findByMatchDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT m FROM Match m WHERE m.league.id = :leagueId AND m.status = :status")
    List<Match> findByLeagueIdAndStatus(@Param("leagueId") Long leagueId, @Param("status") Match.MatchStatus status);
    
    @Query("SELECT m FROM Match m WHERE m.matchDate >= CURRENT_TIMESTAMP ORDER BY m.matchDate ASC")
    List<Match> findUpcomingMatches();
    
    @Query("SELECT m FROM Match m WHERE m.status = 'LIVE'")
    List<Match> findLiveMatches();
    
    @Query("SELECT m FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId) AND m.matchDate >= CURRENT_TIMESTAMP ORDER BY m.matchDate ASC")
    List<Match> findUpcomingMatchesByTeam(@Param("teamId") Long teamId);
    
    @Query("SELECT m FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId) AND m.status = 'FULL_TIME' ORDER BY m.matchDate DESC")
    List<Match> findCompletedMatchesByTeam(@Param("teamId") Long teamId);
    
    @Query("SELECT COUNT(m) FROM Match m WHERE m.league.id = :leagueId AND m.status = 'FULL_TIME'")
    Long countCompletedMatchesByLeague(@Param("leagueId") Long leagueId);
}