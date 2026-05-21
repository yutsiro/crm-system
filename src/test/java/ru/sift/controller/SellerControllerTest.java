package ru.sift.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import ru.sift.exception.ResourceNotFoundException;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.sift.dto.SellerDTO;
import ru.sift.service.SellerService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SellerController.class)
class SellerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SellerService sellerService;

    @Test
    void createSeller_ShouldReturnCreated() throws Exception {
        SellerDTO request = new SellerDTO(null, "Иван", "ivan@email.com", null);
        SellerDTO response = new SellerDTO(1L, "Иван", "ivan@email.com", LocalDateTime.now());

        when(sellerService.createSeller(any(SellerDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    void getSeller_ShouldReturnSeller() throws Exception {
        SellerDTO response = new SellerDTO(1L, "Иван", "ivan@email.com", LocalDateTime.now());
        when(sellerService.getSeller(1L)).thenReturn(response);

        mockMvc.perform(get("/api/sellers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    void getSellers_ShouldReturnPage() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10);
        SellerDTO dto = new SellerDTO(1L, "Иван", "ivan@email.com", LocalDateTime.now());
        Page<SellerDTO> page = new PageImpl<>(List.of(dto), pageable, 1);
        when(sellerService.getSellers(any())).thenReturn(page);

        mockMvc.perform(get("/api/sellers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Иван"));
    }

    @Test
    void updateSeller_ShouldReturnUpdated() throws Exception {
        SellerDTO request = new SellerDTO(null, "Иван Обн", "new@email.com", null);
        SellerDTO response = new SellerDTO(1L, "Иван Обн", "new@email.com", LocalDateTime.now());
        when(sellerService.updateSeller(eq(1L), any(SellerDTO.class))).thenReturn(response);

        mockMvc.perform(put("/api/sellers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Иван Обн"));
    }

    @Test
    void deleteSeller_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/sellers/1"))
                .andExpect(status().isNoContent());
    }

    @Nested
    @DisplayName("Exception handling")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("should return 404 when seller not found")
        void getSeller_notFound_shouldReturn404() throws Exception {
            when(sellerService.getSeller(999L))
                    .thenThrow(new ResourceNotFoundException("Seller not found with id: 999"));

            mockMvc.perform(get("/api/sellers/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.statusCode").value(404))
                    .andExpect(jsonPath("$.message").value("Seller not found with id: 999"));
        }

        @Test
        @DisplayName("should return 400 when validation fails")
        void createSeller_invalidData_shouldReturn400() throws Exception {
            SellerDTO invalid = new SellerDTO(null, "A", "", null);

            mockMvc.perform(post("/api/sellers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.message").value("Validation failed"));
        }
    }
}
