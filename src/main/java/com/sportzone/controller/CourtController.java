package com.sportzone.controller;

import com.sportzone.model.Court;
import com.sportzone.service.CourtService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/courts")
@RequiredArgsConstructor
public class CourtController {

    private final CourtService courtService;

    @GetMapping
    public String listCourts(@RequestParam(defaultValue = "") String keyword,
                             @RequestParam(required = false) String city,
                             @RequestParam(required = false) String district,
                             @RequestParam(required = false) String courtType,
                             @RequestParam(required = false) BigDecimal maxPrice,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "9") int size,
                             Model model) {

        Court.CourtType type = null;
        if (courtType != null && !courtType.isBlank()) {
            try { type = Court.CourtType.valueOf(courtType); } catch (Exception ignored) {}
        }

        Page<Court> courts = courtService.searchCourts(
                city, district, type, maxPrice,
                keyword.isBlank() ? null : keyword,
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        );

        model.addAttribute("courts", courts);
        model.addAttribute("keyword", keyword);
        model.addAttribute("city", city);
        model.addAttribute("district", district);
        model.addAttribute("courtType", courtType);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("courtTypes", Court.CourtType.values());

        return "court/list";
    }

    @GetMapping("/{id}")
    public String courtDetail(@PathVariable Long id, Model model) {
        Court court = courtService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sân"));
        model.addAttribute("court", court);
        return "court/detail";
    }
}
