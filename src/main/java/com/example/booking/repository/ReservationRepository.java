package com.example.booking.repository;

import com.example.booking.entity.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("select r from Reservation r where (:userId is null or r.user.id=:userId) and (:status is null or r.status=:status) and (:minPrice is null or r.price>=:minPrice) and (:maxPrice is null or r.price<=:maxPrice)")
    Page<Reservation> search(@Param("userId") Long userId, @Param("status") ReservationStatus status, @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);

    @Query("select count(r) from Reservation r where r.resource.id=:resourceId and r.status<>com.example.booking.entity.ReservationStatus.CANCELLED and r.startTime < :endTime and r.endTime > :startTime")
    long countOverlapping(@Param("resourceId") Long resourceId, @Param("startTime") java.time.LocalDateTime startTime, @Param("endTime") java.time.LocalDateTime endTime);

    @Query("""
    select count(r)
    from Reservation r
    where r.resource.id = :resourceId
      and r.id <> :reservationId
      and r.status <> com.example.booking.entity.ReservationStatus.CANCELLED
      and r.startTime < :endTime
      and r.endTime > :startTime
    """)
    long countOverlappingForUpdate(
            @Param("reservationId") Long reservationId,
            @Param("resourceId") Long resourceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
