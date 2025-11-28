package com.slms.repository;

import com.slms.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    
    @Query("SELECT v FROM Venue v WHERE v.name LIKE %:keyword% OR v.address LIKE %:keyword%")
    List<Venue> findByNameContainingOrAddressContaining(@Param("keyword") String keyword);
    
    @Query("SELECT v FROM Venue v WHERE v.capacity >= :minCapacity")
    List<Venue> findByCapacityGreaterThanEqual(@Param("minCapacity") Integer minCapacity);
    
    @Query("SELECT v FROM Venue v ORDER BY v.capacity DESC")
    List<Venue> findAllOrderByCapacityDesc();
    
    @Query("SELECT v FROM Venue v WHERE v.address LIKE %:city%")
    List<Venue> findByCity(@Param("city") String city);
}