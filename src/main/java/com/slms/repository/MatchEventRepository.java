package com.slms.repository;

import com.slms.entity.MatchEvent;
import com.slms.entity.Match;
import com.slms.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchEventRepository extends JpaRepository<MatchEvent, Long> {
    
    List<MatchEvent> findByMatch(Match match);
    
    List<MatchEvent> findByMatchOrderByMinuteAsc(Match match);
    
    List<MatchEvent> findByMatchIdOrderByMinuteAsc(Long matchId);
    
    List<MatchEvent> findByPlayer(Player player);
    
    List<MatchEvent> findByEventType(MatchEvent.EventType eventType);
    
    @Query("SELECT me FROM MatchEvent me WHERE me.match.id = :matchId AND me.eventType = :eventType")
    List<MatchEvent> findByMatchIdAndEventType(@Param("matchId") Long matchId, @Param("eventType") MatchEvent.EventType eventType);
    
    @Query("SELECT me FROM MatchEvent me WHERE me.player.id = :playerId AND me.eventType = 'GOAL'")
    List<MatchEvent> findGoalsByPlayer(@Param("playerId") Long playerId);
    
    @Query("SELECT COUNT(me) FROM MatchEvent me WHERE me.player.id = :playerId AND me.eventType = :eventType")
    Long countByPlayerIdAndEventType(@Param("playerId") Long playerId, @Param("eventType") MatchEvent.EventType eventType);
    
    @Query("SELECT me FROM MatchEvent me WHERE me.match.league.id = :leagueId AND me.eventType = 'GOAL' ORDER BY me.timestamp DESC")
    List<MatchEvent> findRecentGoalsByLeague(@Param("leagueId") Long leagueId);
}