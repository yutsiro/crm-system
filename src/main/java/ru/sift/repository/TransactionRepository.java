package ru.sift.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.sift.entity.*;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findBySeller(Seller seller, Pageable pageable);
}
