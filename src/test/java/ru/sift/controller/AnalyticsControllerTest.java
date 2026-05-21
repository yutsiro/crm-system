package ru.sift.controller;

import ru.sift.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.sift.dto.BestPeriodDTO;
import ru.sift.dto.MostProductiveSellerDTO;
import ru.sift.dto.SellerDTO;
import ru.sift.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnalyticsController.class)
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    private MostProductiveSellerDTO mostProductiveDTO;
    private SellerDTO sellerDTO;
    private BestPeriodDTO bestPeriodDTO;

    @BeforeEach
    void setUp() {
        mostProductiveDTO = new MostProductiveSellerDTO(
                1L, "Иван Петров", new BigDecimal("50000.00"), "MONTH", "2025-06-01"
        );
        sellerDTO = new SellerDTO(2L, "Петр Сидоров", "petr@email.com", LocalDateTime.now());
        bestPeriodDTO = new BestPeriodDTO(
                1L, "Иван Петров",
                LocalDateTime.of(2025, 6, 1, 10, 0),
                LocalDateTime.of(2025, 6, 5, 15, 30),
                5L
        );
    }

    @Nested
    @DisplayName("GET /api/analytics/most-productive-seller")
    class GetMostProductiveSellerTests {

        @Test
        @DisplayName("get most productive seller for month - returns 200")
        void getMostProductiveSeller_shouldReturnOk() throws Exception {
            when(analyticsService.getMostProductiveSeller(eq("MONTH"), any(LocalDate.class)))
                    .thenReturn(mostProductiveDTO);

            mockMvc.perform(get("/api/analytics/most-productive-seller")
                            .param("period", "MONTH")
                            .param("date", "2025-06-01"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sellerId").value(1))
                    .andExpect(jsonPath("$.sellerName").value("Иван Петров"));
        }

        @Test
        @DisplayName("get most productive seller with invalid period - returns 400")
        void getMostProductiveSeller_invalidPeriod_shouldReturnBadRequest() throws Exception {
            when(analyticsService.getMostProductiveSeller(eq("WEEK"), any(LocalDate.class)))
                    .thenThrow(new InvalidPeriodException("Invalid period: WEEK. Allowed: DAY, MONTH, QUARTER, YEAR"));

            mockMvc.perform(get("/api/analytics/most-productive-seller")
                            .param("period", "WEEK")
                            .param("date", "2025-06-01"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.message").value("Invalid period: WEEK. Allowed: DAY, MONTH, QUARTER, YEAR"));
        }
    }

    @Nested
    @DisplayName("GET /api/analytics/sellers-with-low-sum")
    class GetSellersWithLowSumTests {

        @Test
        @DisplayName("get sellers with sum less than max - returns 200")
        void getSellersWithLowSum_shouldReturnPage() throws Exception {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<SellerDTO> page = new PageImpl<>(List.of(sellerDTO), pageable, 1);
            when(analyticsService.getSellersWithSumLessThan(any(), any(), any(), any()))
                    .thenReturn(page);

            mockMvc.perform(get("/api/analytics/sellers-with-low-sum")
                            .param("startDate", "2025-01-01")
                            .param("endDate", "2025-12-31")
                            .param("maxSum", "10000")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(2));
        }
    }

    @Nested
    @DisplayName("GET /api/analytics/best-period/{sellerId}")
    class GetBestPeriodTests {

        @Test
        @DisplayName("get best period for existing seller - returns 200")
        void getBestPeriod_existingSeller_shouldReturnOk() throws Exception {
            when(analyticsService.getBestPeriod(1L)).thenReturn(bestPeriodDTO);

            mockMvc.perform(get("/api/analytics/best-period/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sellerId").value(1))
                    .andExpect(jsonPath("$.transactionCount").value(5));
        }

        @Test
        @DisplayName("get best period for non-existing seller - returns 404")
        void getBestPeriod_nonExistingSeller_shouldReturnNotFound() throws Exception {
            when(analyticsService.getBestPeriod(999L))
                    .thenThrow(new ResourceNotFoundException("Seller not found with id: 999"));

            mockMvc.perform(get("/api/analytics/best-period/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.statusCode").value(404))
                    .andExpect(jsonPath("$.message").value("Seller not found with id: 999"));
        }
    }
}
