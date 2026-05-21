package ru.sift.controller;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.sift.dto.TransactionDTO;
import ru.sift.entity.PaymentType;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService transactionService;

    private TransactionDTO sampleTransactionDTO;

    @BeforeEach
    void setUp() {
        sampleTransactionDTO = new TransactionDTO(
                1L,
                10L,
                new BigDecimal("1500.00"),
                PaymentType.CARD,
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("POST /api/transactions")
    class CreateTransactionTests {

        @Test
        @DisplayName("create transaction - returns 201")
        void createTransaction_shouldReturnCreated() throws Exception {
            TransactionDTO request = new TransactionDTO(
                    null, 10L, new BigDecimal("1500.00"), PaymentType.CARD, null
            );
            when(transactionService.createTransaction(any(TransactionDTO.class)))
                    .thenReturn(sampleTransactionDTO);

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.sellerId").value(10));
        }

        @Test
        @DisplayName("create transaction with invalid sellerId - returns 400")
        void createTransaction_invalidSellerId_shouldReturn400() throws Exception {
            TransactionDTO request = new TransactionDTO(
                    null, null, new BigDecimal("1500.00"), PaymentType.CARD, null
            );

            mockMvc.perform(post("/api/transactions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/transactions/{id}")
    class GetTransactionTests {

        @Test
        @DisplayName("get existing transaction - returns 200")
        void getTransaction_existing_shouldReturnOk() throws Exception {
            when(transactionService.getTransaction(1L)).thenReturn(sampleTransactionDTO);

            mockMvc.perform(get("/api/transactions/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1));
        }

        @Test
        @DisplayName("get non-existing transaction - returns 404")
        void getTransaction_nonExisting_shouldReturnNotFound() throws Exception {
            when(transactionService.getTransaction(999L))
                    .thenThrow(new ResourceNotFoundException("Transaction not found with id: 999"));

            mockMvc.perform(get("/api/transactions/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.statusCode").value(404))
                    .andExpect(jsonPath("$.message").value("Transaction not found with id: 999"));
        }
    }

    @Nested
    @DisplayName("GET /api/transactions")
    class GetTransactionsTests {

        @Test
        @DisplayName("get all transactions with pagination - returns 200")
        void getTransactions_shouldReturnPage() throws Exception {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<TransactionDTO> page = new PageImpl<>(List.of(sampleTransactionDTO), pageable, 1);
            when(transactionService.getTransactions(any())).thenReturn(page);

            mockMvc.perform(get("/api/transactions")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(1));
        }
    }
}
