package ru.sift.dto;

import java.time.LocalDateTime;

public record BestPeriodDTO(
        Long sellerId,
        String sellerName,
        LocalDateTime startDate,
        LocalDateTime endDate,
        long transactionCount
) {}
