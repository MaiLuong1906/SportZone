package com.sportzone.service;

import com.sportzone.model.Court;
import com.sportzone.repository.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourtService {

    private final CourtRepository courtRepository;

    public Page<Court> searchCourts(String city, String district,
                                    Court.CourtType courtType, BigDecimal maxPrice,
                                    String keyword, Pageable pageable) {
        return courtRepository.searchCourts(city, district, courtType, maxPrice, keyword, pageable);
    }

    public Optional<Court> findById(Long id) {
        return courtRepository.findById(id);
    }

    public List<Court> findByOwnerId(Long ownerId) {
        return courtRepository.findByOwnerId(ownerId);
    }

    public Page<Court> findAll(Pageable pageable) {
        return courtRepository.findAll(pageable);
    }

    @Transactional
    public Court save(Court court) {
        return courtRepository.save(court);
    }

    @Transactional
    public void delete(Long id) {
        courtRepository.deleteById(id);
    }

    @Transactional
    public void updateStatus(Long courtId, Court.CourtStatus status) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sân: " + courtId));
        court.setStatus(status);
        courtRepository.save(court);
    }
}
