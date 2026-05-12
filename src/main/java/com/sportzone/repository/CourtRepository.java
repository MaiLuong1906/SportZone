package com.sportzone.repository;

import com.sportzone.model.Court;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CourtRepository extends JpaRepository<Court, Long> {

    List<Court> findByOwnerId(Long ownerId);

    Page<Court> findByStatus(Court.CourtStatus status, Pageable pageable);

    @Query("""
            SELECT c FROM Court c
            WHERE c.status = 'ACTIVE'
              AND (:city IS NULL OR c.city = :city)
              AND (:district IS NULL OR c.district = :district)
              AND (:courtType IS NULL OR c.courtType = :courtType)
              AND (:maxPrice IS NULL OR c.pricePerHour <= :maxPrice)
              AND (:keyword IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY c.createdAt DESC
            """)
    Page<Court> searchCourts(
            @Param("city") String city,
            @Param("district") String district,
            @Param("courtType") Court.CourtType courtType,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
