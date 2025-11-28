package com.slms.repository;

import com.slms.entity.League;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeagueRepository extends JpaRepository<League, Long> {
    
    List<League> findByStatus(League.LeagueStatus status);
    
    List<League> findBySportType(League.SportType sportType);
    
    List<League> findBySeason(String season);
    
    @Query("SELECT l FROM League l WHERE l.startDate >= :startDate AND l.endDate <= :endDate")
    List<League> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT l FROM League l WHERE l.name LIKE %:keyword% OR l.description LIKE %:keyword%")
    List<League> findByNameContainingOrDescriptionContaining(@Param("keyword") String keyword);
    
    @Query("SELECT l FROM League l WHERE l.status = 'ACTIVE' ORDER BY l.startDate ASC")
    List<League> findActiveLeaguesOrderByStartDate();
    
    @Query("SELECT l FROM League l WHERE l.startDate <= CURRENT_DATE AND l.endDate >= CURRENT_DATE")
    List<League> findCurrentLeagues();
    
    @Query("SELECT COUNT(l) FROM League l WHERE l.sportType = :sportType AND l.status = :status")
    Long countBySportTypeAndStatus(@Param("sportType") League.SportType sportType, @Param("status") League.LeagueStatus status);
}