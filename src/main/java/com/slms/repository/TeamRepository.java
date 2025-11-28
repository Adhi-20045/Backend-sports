package com.slms.repository;

import com.slms.entity.Team;
import com.slms.entity.League;
import com.slms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    
    List<Team> findByLeague(League league);
    
    List<Team> findByLeagueId(Long leagueId);
    
    Optional<Team> findByManager(User manager);
    
    List<Team> findByStatus(Team.TeamStatus status);
    
    @Query("SELECT t FROM Team t WHERE t.league.id = :leagueId AND t.status = :status")
    List<Team> findByLeagueIdAndStatus(@Param("leagueId") Long leagueId, @Param("status") Team.TeamStatus status);
    
    @Query("SELECT t FROM Team t WHERE t.name LIKE %:keyword%")
    List<Team> findByNameContaining(@Param("keyword") String keyword);
    
    @Query("SELECT t FROM Team t WHERE t.manager.id = :managerId")
    Optional<Team> findByManagerId(@Param("managerId") Long managerId);
    
    @Query("SELECT COUNT(t) FROM Team t WHERE t.league.id = :leagueId")
    Long countByLeagueId(@Param("leagueId") Long leagueId);
    
    @Query("SELECT t FROM Team t JOIN t.players p WHERE p.user.id = :userId")
    Optional<Team> findByPlayerId(@Param("userId") Long userId);
    
    boolean existsByNameAndLeague(String name, League league);
}