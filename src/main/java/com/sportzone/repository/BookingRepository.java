package com.sportzone.repository;

import com.sportzone.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Booking> findByCourtOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    List<Booking> findByCourtIdAndBookingDate(Long courtId, LocalDate date);

    // Kiểm tra trùng lịch
    @Query("""
            SELECT COUNT(b) > 0 FROM Booking b
            WHERE b.court.id = :courtId
              AND b.bookingDate = :date
              AND b.status NOT IN ('CANCELLED')
              AND (
                  (b.startTime < :endTime AND b.endTime > :startTime)
              )
            """)
    boolean existsConflict(
            @Param("courtId") Long courtId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

    // Thống kê doanh thu theo tháng cho owner
    @Query("""
            SELECT SUM(b.totalPrice) FROM Booking b
            WHERE b.court.owner.id = :ownerId
              AND b.status = 'COMPLETED'
              AND b.paymentStatus = 'PAID'
              AND YEAR(b.bookingDate) = :year
              AND MONTH(b.bookingDate) = :month
            """)
    java.math.BigDecimal sumRevenueByOwnerAndMonth(
            @Param("ownerId") Long ownerId,
            @Param("year") int year,
            @Param("month") int month
    );
}
