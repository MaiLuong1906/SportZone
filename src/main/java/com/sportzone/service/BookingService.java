package com.sportzone.service;

import com.sportzone.model.Booking;
import com.sportzone.model.Court;
import com.sportzone.model.User;
import com.sportzone.repository.BookingRepository;
import com.sportzone.repository.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;

    public Page<Booking> findByUserId(Long userId, Pageable pageable) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Page<Booking> findByOwnerId(Long ownerId, Pageable pageable) {
        return bookingRepository.findByCourtOwnerIdOrderByCreatedAtDesc(ownerId, pageable);
    }

    @Transactional
    public Booking createBooking(User user, Long courtId,
                                  LocalDate bookingDate,
                                  LocalTime startTime, LocalTime endTime,
                                  Booking.PaymentMethod paymentMethod,
                                  String note) {

        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sân: " + courtId));

        if (court.getStatus() != Court.CourtStatus.ACTIVE) {
            throw new IllegalStateException("Sân hiện không nhận đặt lịch");
        }

        boolean conflict = bookingRepository.existsConflict(courtId, bookingDate, startTime, endTime);
        if (conflict) {
            throw new IllegalStateException("Khung giờ này đã có người đặt, vui lòng chọn khung giờ khác");
        }

        long hours = ChronoUnit.HOURS.between(startTime, endTime);
        BigDecimal totalPrice = court.getPricePerHour()
                .multiply(BigDecimal.valueOf(hours));

        Booking booking = Booking.builder()
                .user(user)
                .court(court)
                .bookingDate(bookingDate)
                .startTime(startTime)
                .endTime(endTime)
                .totalPrice(totalPrice)
                .paymentMethod(paymentMethod)
                .note(note)
                .status(Booking.BookingStatus.PENDING)
                .build();

        return bookingRepository.save(booking);
    }

    @Transactional
    public void confirmBooking(Long bookingId) {
        updateStatus(bookingId, Booking.BookingStatus.CONFIRMED);
    }

    @Transactional
    public void cancelBooking(Long bookingId, String reason) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking: " + bookingId));
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledReason(reason);
        bookingRepository.save(booking);
    }

    @Transactional
    public void completeBooking(Long bookingId) {
        updateStatus(bookingId, Booking.BookingStatus.COMPLETED);
    }

    private void updateStatus(Long bookingId, Booking.BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking: " + bookingId));
        booking.setStatus(status);
        bookingRepository.save(booking);
    }

    public BigDecimal getMonthlyRevenue(Long ownerId, int year, int month) {
        BigDecimal revenue = bookingRepository.sumRevenueByOwnerAndMonth(ownerId, year, month);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }
}
