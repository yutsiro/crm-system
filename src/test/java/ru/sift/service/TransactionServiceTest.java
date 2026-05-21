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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.sift.dto.TransactionDTO;
import ru.sift.entity.PaymentType;
import ru.sift.entity.Seller;
import ru.sift.entity.Transaction;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;
import ru.sift.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Seller seller;
    private Transaction transaction;
    private TransactionDTO transactionDTO;

    @BeforeEach
    void setUp() {
        seller = new Seller("Иван", "ivan@email.com", LocalDateTime.now());
        seller.setId(1L);

        transaction = new Transaction(seller, new BigDecimal("1500.00"), PaymentType.CARD, LocalDateTime.now());
        transaction.setId(1L);

        transactionDTO = new TransactionDTO(null, 1L, new BigDecimal("1500.00"), PaymentType.CARD, null);
    }

    @Nested
    @DisplayName("createTransaction")
    class CreateTransactionTests {

        @Test
        @DisplayName("should create transaction when seller exists")
        void createTransaction_sellerExists_shouldSaveAndReturn() {
            when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
            when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

            TransactionDTO result = transactionService.createTransaction(transactionDTO);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.sellerId()).isEqualTo(1L);
            assertThat(result.amount()).isEqualTo(new BigDecimal("1500.00"));
            verify(transactionRepository, times(1)).save(any(Transaction.class));
        }

        @Test
        @DisplayName("should throw exception when seller not found")
        void createTransaction_sellerNotFound_shouldThrowException() {
            when(sellerRepository.findById(99L)).thenReturn(Optional.empty());
            TransactionDTO dto = new TransactionDTO(null, 99L, new BigDecimal("100"), PaymentType.CASH, null);

            assertThatThrownBy(() -> transactionService.createTransaction(dto))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Seller not found with id: 99");
        }
    }

    @Nested
    @DisplayName("getTransaction")
    class GetTransactionTests {

        @Test
        @DisplayName("should return transaction when exists")
        void getTransaction_exists_shouldReturn() {
            when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

            TransactionDTO result = transactionService.getTransaction(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.amount()).isEqualTo(new BigDecimal("1500.00"));
        }

        @Test
        @DisplayName("should throw exception when not found")
        void getTransaction_notFound_shouldThrowException() {
            when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transactionService.getTransaction(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Transaction not found with id: 999");
        }
    }

    @Nested
    @DisplayName("getTransactions")
    class GetTransactionsTests {

        @Test
        @DisplayName("should return page of transactions")
        void getTransactions_shouldReturnPage() {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<Transaction> page = new PageImpl<>(List.of(transaction), pageable, 1);
            when(transactionRepository.findAll(pageable)).thenReturn(page);

            Page<TransactionDTO> result = transactionService.getTransactions(pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().amount()).isEqualTo(new BigDecimal("1500.00"));
        }
    }

    @Nested
    @DisplayName("getTransactionsBySeller")
    class GetTransactionsBySellerTests {

        @Test
        @DisplayName("should return transactions for specific seller")
        void getTransactionsBySeller_shouldReturnPage() {
            when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
            PageRequest pageable = PageRequest.of(0, 10);
            Page<Transaction> page = new PageImpl<>(List.of(transaction), pageable, 1);
            when(transactionRepository.findBySeller(seller, pageable)).thenReturn(page);

            Page<TransactionDTO> result = transactionService.getTransactionsBySeller(1L, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().sellerId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("should throw exception when seller not found")
        void getTransactionsBySeller_sellerNotFound_shouldThrowException() {
            when(sellerRepository.findById(999L)).thenReturn(Optional.empty());
            PageRequest pageable = PageRequest.of(0, 10);

            assertThatThrownBy(() -> transactionService.getTransactionsBySeller(999L, pageable))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Seller not found with id: 999");
        }
    }
}
