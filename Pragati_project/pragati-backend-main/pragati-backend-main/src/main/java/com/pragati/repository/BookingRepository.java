package com.pragati.repository;

import com.pragati.model.Booking;
import com.pragati.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUser(User user);
    
    List<Booking> findByUserOrderByCreatedAtDesc(User user);
    
    List<Booking> findByStatus(String status);
    
    // Find bookings for a specific service provider
    @Query("SELECT b FROM Booking b " +
           "WHERE b.service.provider.id = :providerId " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findBookingsByProviderId(@Param("providerId") Long providerId);
}