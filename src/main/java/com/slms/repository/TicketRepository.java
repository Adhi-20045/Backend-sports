package com.slms.repository;

import com.slms.entity.Ticket;
import com.slms.entity.Match;
import com.slms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByMatch(Match match);
    
    List<Ticket> findByMatchId(Long matchId);
    
    List<Ticket> findByUser(User user);
    
    List<Ticket> findByUserId(Long userId);
    
    List<Ticket> findByStatus(Ticket.TicketStatus status);
    
    @Query("SELECT t FROM Ticket t WHERE t.match.id = :matchId AND t.status = :status")
    List<Ticket> findByMatchIdAndStatus(@Param("matchId") Long matchId, @Param("status") Ticket.TicketStatus status);
    
    @Query("SELECT t FROM Ticket t WHERE t.user.id = :userId AND t.status = :status")
    List<Ticket> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Ticket.TicketStatus status);
    
    Optional<Ticket> findByQrCode(String qrCode);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.match.id = :matchId AND t.status = 'ACTIVE'")
    Long countActiveTicketsByMatch(@Param("matchId") Long matchId);
    
    @Query("SELECT SUM(t.price) FROM Ticket t WHERE t.match.id = :matchId AND t.status IN ('ACTIVE', 'USED')")
    Double getTotalRevenueByMatch(@Param("matchId") Long matchId);
    
    @Query("SELECT t FROM Ticket t WHERE t.match.league.id = :leagueId")
    List<Ticket> findByLeagueId(@Param("leagueId") Long leagueId);
}