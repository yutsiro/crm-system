package ru.sift.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sift.dto.SellerDTO;
import ru.sift.entity.Seller;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;

@Service
public class SellerService {
    private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    @Transactional
    public SellerDTO createSeller(SellerDTO dto) {
        Seller seller = new Seller(
                dto.name(),
                dto.contactInfo(),
                java.time.LocalDateTime.now()
        );
        Seller saved = sellerRepository.save(seller);
        return new SellerDTO(
                saved.getId(),
                saved.getName(),
                saved.getContactInfo(),
                saved.getRegistrationDate()
        );
    }

    public SellerDTO getSeller(Long id) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + id));
        return new SellerDTO(
                seller.getId(),
                seller.getName(),
                seller.getContactInfo(),
                seller.getRegistrationDate()
        );
    }

    public Page<SellerDTO> getSellers(Pageable pageable) {
        return sellerRepository.findAll(pageable)
                .map(seller -> new SellerDTO(
                        seller.getId(),
                        seller.getName(),
                        seller.getContactInfo(),
                        seller.getRegistrationDate()
                ));
    }

    @Transactional
    public SellerDTO updateSeller(Long id, SellerDTO dto) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + id));
        seller.setName(dto.name());
        seller.setContactInfo(dto.contactInfo());
        Seller updated = sellerRepository.save(seller);
        return new SellerDTO(
                updated.getId(),
                updated.getName(),
                updated.getContactInfo(),
                updated.getRegistrationDate()
        );
    }

    @Transactional
    public void deleteSeller(Long id) {
        if (!sellerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Seller not found with id: " + id);
        }
        sellerRepository.deleteById(id);
    }
}
