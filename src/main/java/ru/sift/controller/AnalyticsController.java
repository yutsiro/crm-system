package ru.sift.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.sift.dto.MostProductiveSellerDTO;
import ru.sift.dto.SellerDTO;
import ru.sift.dto.BestPeriodDTO;
import ru.sift.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/most-productive-seller")
    public ResponseEntity<MostProductiveSellerDTO> getMostProductiveSeller(
            @RequestParam String period,
            @RequestParam LocalDate date) {
        MostProductiveSellerDTO response = analyticsService.getMostProductiveSeller(period, date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sellers-with-low-sum")
    public ResponseEntity<Page<SellerDTO>> getSellersWithSumLessThan(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam BigDecimal maxSum,
            Pageable pageable) {
        Page<SellerDTO> responses = analyticsService.getSellersWithSumLessThan(startDate, endDate, maxSum, pageable);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/best-period/{sellerId}")
    public ResponseEntity<BestPeriodDTO> getBestPeriod(@PathVariable Long sellerId) {
        BestPeriodDTO response = analyticsService.getBestPeriod(sellerId);
        return ResponseEntity.ok(response);
    }
}
