package com.slms.repository;

import com.slms.entity.Player;
import com.slms.entity.Team;
import com.slms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    
    List<Player> findByTeam(Team team);
    
    List<Player> findByTeamId(Long teamId);
    
    Optional<Player> findByUser(User user);
    
    Optional<Player> findByUserId(Long userId);
    
    List<Player> findByStatus(Player.PlayerStatus status);
    
    @Query("SELECT p FROM Player p WHERE p.team.id = :teamId AND p.status = :status")
    List<Player> findByTeamIdAndStatus(@Param("teamId") Long teamId, @Param("status") Player.PlayerStatus status);
    
    @Query("SELECT p FROM Player p WHERE p.team.id = :teamId AND p.jerseyNumber = :jerseyNumber")
    Optional<Player> findByTeamIdAndJerseyNumber(@Param("teamId") Long teamId, @Param("jerseyNumber") Integer jerseyNumber);
    
    @Query("SELECT p FROM Player p WHERE p.position = :position")
    List<Player> findByPosition(@Param("position") String position);
    
    @Query("SELECT p FROM Player p WHERE p.team.league.id = :leagueId")
    List<Player> findByLeagueId(@Param("leagueId") Long leagueId);
    
    @Query("SELECT p FROM Player p ORDER BY p.totalGoals DESC")
    List<Player> findTopScorers();
    
    @Query("SELECT p FROM Player p WHERE p.team.league.id = :leagueId ORDER BY p.totalGoals DESC")
    List<Player> findTopScorersByLeague(@Param("leagueId") Long leagueId);
    
    @Query("SELECT COUNT(p) FROM Player p WHERE p.team.id = :teamId AND p.status = 'ACTIVE'")
    Long countActivePlayersByTeam(@Param("teamId") Long teamId);
    
    boolean existsByTeamAndJerseyNumber(Team team, Integer jerseyNumber);
}