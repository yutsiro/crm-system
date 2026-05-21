package ru.sift.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ru.sift.entity.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDTO(
        Long id,

        @NotNull(message = "Seller ID is required")
        Long sellerId,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        @NotNull(message = "Payment type is required")
        PaymentType paymentType,

        LocalDateTime transactionDate
) {}
