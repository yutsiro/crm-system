package ru.sift.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import ru.sift.dto.BestPeriodDTO;
import ru.sift.dto.MostProductiveSellerDTO;
import ru.sift.dto.SellerDTO;
import ru.sift.entity.PaymentType;
import ru.sift.entity.Seller;
import ru.sift.entity.Transaction;
import ru.sift.exception.InvalidPeriodException;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;
import ru.sift.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private Seller seller1;
    private Seller seller2;
    private Transaction transaction1;
    private Transaction transaction2;
    private Transaction transaction3;

    @BeforeEach
    void setUp() {
        seller1 = new Seller("Иван", "ivan@email.com", LocalDateTime.now());
        seller1.setId(1L);

        seller2 = new Seller("Петр", "petr@email.com", LocalDateTime.now());
        seller2.setId(2L);

        transaction1 = new Transaction(seller1, new BigDecimal("1000"), PaymentType.CARD,
                LocalDateTime.of(2025, 6, 15, 10, 0));
        transaction1.setId(1L);

        transaction2 = new Transaction(seller1, new BigDecimal("2000"), PaymentType.CASH,
                LocalDateTime.of(2025, 6, 20, 14, 0));
        transaction2.setId(2L);

        transaction3 = new Transaction(seller2, new BigDecimal("500"), PaymentType.CARD,
                LocalDateTime.of(2025, 6, 10, 9, 0));
        transaction3.setId(3L);
    }

    @Nested
    @DisplayName("getMostProductiveSeller")
    class GetMostProductiveSellerTests {

        @Test
        @DisplayName("should return most productive seller for month")
        void getMostProductiveSeller_month_shouldReturnSeller1() {
            when(transactionRepository.findAll()).thenReturn(List.of(transaction1, transaction2, transaction3));

            MostProductiveSellerDTO result = analyticsService.getMostProductiveSeller("MONTH", LocalDate.of(2025, 6, 1));

            assertThat(result.sellerId()).isEqualTo(1L);
            assertThat(result.totalAmount()).isEqualTo(new BigDecimal("3000"));
        }

        @Test
        @DisplayName("should throw exception when no transactions in period")
        void getMostProductiveSeller_noTransactions_shouldThrowException() {
            when(transactionRepository.findAll()).thenReturn(List.of());

            assertThatThrownBy(() -> analyticsService.getMostProductiveSeller("MONTH", LocalDate.of(2025, 6, 1)))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("No transactions found");
        }

        @Test
        @DisplayName("should throw exception for invalid period")
        void getMostProductiveSeller_invalidPeriod_shouldThrowException() {
            assertThatThrownBy(() -> analyticsService.getMostProductiveSeller("WEEK", LocalDate.now()))
                    .isInstanceOf(InvalidPeriodException.class)
                    .hasMessageContaining("Invalid period: WEEK");
        }
    }

    @Nested
    @DisplayName("getSellersWithSumLessThan")
    class GetSellersWithSumLessThanTests {

        @Test
        @DisplayName("should return sellers with sum less than max")
        void getSellersWithSumLessThan_shouldFilterCorrectly() {
            when(transactionRepository.findAll()).thenReturn(List.of(transaction1, transaction2, transaction3));
            when(sellerRepository.findAll()).thenReturn(List.of(seller1, seller2));

            LocalDate start = LocalDate.of(2025, 6, 1);
            LocalDate end = LocalDate.of(2025, 6, 30);
            PageRequest pageable = PageRequest.of(0, 10);

            Page<SellerDTO> result = analyticsService.getSellersWithSumLessThan(start, end, new BigDecimal("2000"), pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().id()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("getBestPeriod")
    class GetBestPeriodTests {

        @Test
        @DisplayName("should return best period for seller with transactions")
        void getBestPeriod_withTransactions_shouldReturnBestPeriod() {
            Transaction t1 = new Transaction(seller1, new BigDecimal("100"), PaymentType.CARD,
                    LocalDateTime.of(2025, 6, 1, 10, 0));
            Transaction t2 = new Transaction(seller1, new BigDecimal("200"), PaymentType.CARD,
                    LocalDateTime.of(2025, 6, 2, 11, 0));
            Transaction t3 = new Transaction(seller1, new BigDecimal("300"), PaymentType.CARD,
                    LocalDateTime.of(2025, 6, 5, 9, 0));
            t1.setId(1L);
            t2.setId(2L);
            t3.setId(3L);

            when(sellerRepository.findById(1L)).thenReturn(java.util.Optional.of(seller1));
            when(transactionRepository.findAll()).thenReturn(List.of(t1, t2, t3));

            BestPeriodDTO result = analyticsService.getBestPeriod(1L);

            System.out.println("=== DEBUG ===");
            System.out.println("sellerId: " + result.sellerId());
            System.out.println("transactionCount: " + result.transactionCount());
            System.out.println("startDate: " + result.startDate());
            System.out.println("endDate: " + result.endDate());
            System.out.println("=============");

            assertThat(result.sellerId()).isEqualTo(1L);
            assertThat(result.transactionCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("should return zero count for seller with no transactions")
        void getBestPeriod_noTransactions_shouldReturnZeroCount() {
            when(sellerRepository.findById(1L)).thenReturn(java.util.Optional.of(seller1));
            when(transactionRepository.findAll()).thenReturn(List.of());

            BestPeriodDTO result = analyticsService.getBestPeriod(1L);

            assertThat(result.sellerId()).isEqualTo(1L);
            assertThat(result.transactionCount()).isEqualTo(0);
            assertThat(result.startDate()).isNull();
            assertThat(result.endDate()).isNull();
        }

        @Test
        @DisplayName("should throw exception when seller not found")
        void getBestPeriod_sellerNotFound_shouldThrowException() {
            when(sellerRepository.findById(999L)).thenReturn(java.util.Optional.empty());

            assertThatThrownBy(() -> analyticsService.getBestPeriod(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Seller not found with id: 999");
        }
    }

    @Nested
    @DisplayName("Edge cases")
    class EdgeCaseTests {
        @Test
        @DisplayName("should handle empty transactions list")
        void getMostProductiveSeller_noTransactions_shouldThrowException() {
            when(transactionRepository.findAll()).thenReturn(List.of());

            assertThatThrownBy(() -> analyticsService.getMostProductiveSeller("MONTH", LocalDate.now()))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("No transactions found");
        }

        @Test
        @DisplayName("should handle seller with no transactions")
        void getSellersWithSumLessThan_sellerWithNoTransactions_shouldBeIncluded() {
            Seller seller3 = new Seller("Без транзакций", "no@test.com", LocalDateTime.now());
            seller3.setId(3L);

            when(transactionRepository.findAll()).thenReturn(List.of(transaction1, transaction2));
            when(sellerRepository.findAll()).thenReturn(List.of(seller1, seller2, seller3));

            PageRequest pageable = PageRequest.of(0, 10);
            Page<SellerDTO> result = analyticsService.getSellersWithSumLessThan(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31),
                    new BigDecimal("1000"),
                    pageable
            );

            assertThat(result.getContent()).anyMatch(s -> s.name().equals("Без транзакций"));
        }
    }
}
