package ru.sift.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.sift.dto.BestPeriodDTO;
import ru.sift.dto.MostProductiveSellerDTO;
import ru.sift.dto.SellerDTO;
import ru.sift.entity.Seller;
import ru.sift.entity.Transaction;
import ru.sift.exception.InvalidPeriodException;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;
import ru.sift.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final SellerRepository sellerRepository;
    private final TransactionRepository transactionRepository;

    public AnalyticsService(SellerRepository sellerRepository, TransactionRepository transactionRepository) {
        this.sellerRepository = sellerRepository;
        this.transactionRepository = transactionRepository;
    }

    public MostProductiveSellerDTO getMostProductiveSeller(String period, LocalDate date) {
        LocalDateTime start;
        LocalDateTime end;

        switch (period.toUpperCase()) {
            case "DAY":
                start = date.atStartOfDay();
                end = date.atTime(LocalTime.MAX);
                break;
            case "MONTH":
                start = date.withDayOfMonth(1).atStartOfDay();
                end = date.with(TemporalAdjusters.lastDayOfMonth()).atTime(LocalTime.MAX);
                break;
            case "QUARTER":
                int quarterMonth = ((date.getMonthValue() - 1) / 3) * 3 + 1;
                start = LocalDate.of(date.getYear(), quarterMonth, 1).atStartOfDay();
                end = LocalDate.of(date.getYear(), quarterMonth + 2, 1)
                        .with(TemporalAdjusters.lastDayOfMonth()).atTime(LocalTime.MAX);
                break;
            case "YEAR":
                start = LocalDate.of(date.getYear(), 1, 1).atStartOfDay();
                end = LocalDate.of(date.getYear(), 12, 31).atTime(LocalTime.MAX);
                break;
            default:
                throw new InvalidPeriodException("Invalid period: " + period + ". Allowed: DAY, MONTH, QUARTER, YEAR");
        }

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(t -> t.getTransactionDate().isAfter(start) && t.getTransactionDate().isBefore(end))
                .toList();

        Map<Seller, BigDecimal> sumBySeller = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getSeller,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        if (sumBySeller.isEmpty()) {
            throw new ResourceNotFoundException("No transactions found for period: " + period + " with date: " + date);
        }

        Map.Entry<Seller, BigDecimal> mostProductive = sumBySeller.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow();

        return new MostProductiveSellerDTO(
                mostProductive.getKey().getId(),
                mostProductive.getKey().getName(),
                mostProductive.getValue(),
                period,
                date.toString()
        );
    }

    public Page<SellerDTO> getSellersWithSumLessThan(LocalDate startDate, LocalDate endDate, BigDecimal maxSum, Pageable pageable) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(t -> t.getTransactionDate().isAfter(start) && t.getTransactionDate().isBefore(end))
                .toList();

        Map<Long, BigDecimal> sumBySellerId = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getSeller().getId(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        List<Seller> allSellers = sellerRepository.findAll();

        List<SellerDTO> filtered = allSellers.stream()
                .filter(seller -> sumBySellerId.getOrDefault(seller.getId(), BigDecimal.ZERO).compareTo(maxSum) < 0)
                .map(seller -> new SellerDTO(
                        seller.getId(),
                        seller.getName(),
                        seller.getContactInfo(),
                        seller.getRegistrationDate()
                ))
                .toList();

        int startIdx = (int) pageable.getOffset();
        int endIdx = Math.min(startIdx + pageable.getPageSize(), filtered.size());
        List<SellerDTO> pageContent = filtered.subList(startIdx, endIdx);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    public BestPeriodDTO getBestPeriod(Long sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + sellerId));

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(t -> t.getSeller().getId().equals(sellerId))
                .sorted(Comparator.comparing(Transaction::getTransactionDate))
                .toList();

        if (transactions.isEmpty()) {
            return new BestPeriodDTO(sellerId, seller.getName(), null, null, 0);
        }

        int maxCount = 1;
        LocalDateTime bestStart = transactions.getFirst().getTransactionDate();
        LocalDateTime bestEnd = transactions.getFirst().getTransactionDate();

        int currentCount = 1;
        LocalDateTime currentStart = transactions.getFirst().getTransactionDate();

        for (int i = 1; i < transactions.size(); i++) {
            LocalDateTime prevDate = transactions.get(i - 1).getTransactionDate();
            LocalDateTime currDate = transactions.get(i).getTransactionDate();

            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(
                    prevDate.toLocalDate(),
                    currDate.toLocalDate()
            );

            if (daysBetween == 1) {
                currentCount++;
            } else {
                if (currentCount > maxCount) {
                    maxCount = currentCount;
                    bestStart = currentStart;
                    bestEnd = prevDate;
                }
                currentCount = 1;
                currentStart = currDate;
            }
        }

        if (currentCount > maxCount) {
            maxCount = currentCount;
            bestStart = currentStart;
            bestEnd = transactions.getLast().getTransactionDate();
        }

        return new BestPeriodDTO(sellerId, seller.getName(), bestStart, bestEnd, maxCount);
    }
}
