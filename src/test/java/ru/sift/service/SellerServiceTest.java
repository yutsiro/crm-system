package ru.sift.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.sift.dto.SellerDTO;
import ru.sift.entity.Seller;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerService sellerService;

    private Seller seller;
    private SellerDTO sellerDTO;

    @BeforeEach
    void setUp() {
        seller = new Seller("Иван", "ivan@email.com", LocalDateTime.now());
        seller.setId(1L);
        sellerDTO = new SellerDTO(null, "Иван", "ivan@email.com", null);
    }

    @Test
    void createSeller_ShouldSaveAndReturnDto() {
        when(sellerRepository.save(any(Seller.class))).thenReturn(seller);

        SellerDTO result = sellerService.createSeller(sellerDTO);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Иван");
        verify(sellerRepository, times(1)).save(any(Seller.class));
    }

    @Test
    void getSeller_WhenExists_ShouldReturnDto() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));

        SellerDTO result = sellerService.getSeller(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Иван");
    }

    @Test
    void getSeller_WhenNotFound_ShouldThrowException() {
        when(sellerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sellerService.getSeller(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Seller not found with id: 99");
    }

    @Test
    void getSellers_ShouldReturnPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Seller> page = new PageImpl<>(List.of(seller));
        when(sellerRepository.findAll(pageable)).thenReturn(page);

        Page<SellerDTO> result = sellerService.getSellers(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().name()).isEqualTo("Иван");
    }

    @Test
    void updateSeller_WhenExists_ShouldUpdateAndReturn() {
        SellerDTO updateDto = new SellerDTO(null, "Иван Обновленный", "new@email.com", null);
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(sellerRepository.save(any(Seller.class))).thenReturn(seller);

        SellerDTO result = sellerService.updateSeller(1L, updateDto);

        assertThat(result.name()).isEqualTo("Иван Обновленный");
        verify(sellerRepository).save(any(Seller.class));
    }

    @Test
    void deleteSeller_WhenExists_ShouldDelete() {
        when(sellerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(sellerRepository).deleteById(1L);

        sellerService.deleteSeller(1L);

        verify(sellerRepository).deleteById(1L);
    }

    @Test
    void deleteSeller_WhenNotFound_ShouldThrowException() {
        when(sellerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> sellerService.deleteSeller(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
