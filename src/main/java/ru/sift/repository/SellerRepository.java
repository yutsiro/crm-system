package ru.sift.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.sift.entity.Seller;

import java.time.LocalDateTime;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    Page<Seller> findByRegistrationDate(LocalDateTime registrationDate, Pageable pageable);
}
