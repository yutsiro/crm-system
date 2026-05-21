package ru.sift.dto;

import java.math.BigDecimal;

public record MostProductiveSellerDTO(
        Long sellerId,
        String sellerName,
        BigDecimal totalAmount,
        String period,
        String periodDate
) {}
