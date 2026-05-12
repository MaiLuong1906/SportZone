package com.sportzone.repository;

import com.sportzone.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCourtIdOrderByCreatedAtDesc(Long courtId);

    Optional<Review> findByUserIdAndCourtId(Long userId, Long courtId);

    boolean existsByUserIdAndCourtId(Long userId, Long courtId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.court.id = :courtId")
    Double findAverageRatingByCourtId(@Param("courtId") Long courtId);
}
