package ru.sift.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sift.dto.TransactionDTO;
import ru.sift.entity.Seller;
import ru.sift.entity.Transaction;
import ru.sift.exception.ResourceNotFoundException;
import ru.sift.repository.SellerRepository;
import ru.sift.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final SellerRepository sellerRepository;

    public TransactionService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
        this.transactionRepository = transactionRepository;
        this.sellerRepository = sellerRepository;
    }

    @Transactional
    public TransactionDTO createTransaction(TransactionDTO dto) {
        Seller seller = sellerRepository.findById(dto.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + dto.sellerId()));

        Transaction transaction = new Transaction(
                seller,
                dto.amount(),
                dto.paymentType(),
                java.time.LocalDateTime.now()
        );
        Transaction saved = transactionRepository.save(transaction);
        return new TransactionDTO(
                saved.getId(),
                saved.getSeller().getId(),
                saved.getAmount(),
                saved.getPaymentType(),
                saved.getTransactionDate()
        );
    }

    public TransactionDTO getTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        return new TransactionDTO(
                transaction.getId(),
                transaction.getSeller().getId(),
                transaction.getAmount(),
                transaction.getPaymentType(),
                transaction.getTransactionDate()
        );
    }

    public Page<TransactionDTO> getTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(t -> new TransactionDTO(
                        t.getId(),
                        t.getSeller().getId(),
                        t.getAmount(),
                        t.getPaymentType(),
                        t.getTransactionDate()
                ));
    }

    public Page<TransactionDTO> getTransactionsBySeller(Long sellerId, Pageable pageable) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + sellerId));
        return transactionRepository.findBySeller(seller, pageable)
                .map(t -> new TransactionDTO(
                        t.getId(),
                        t.getSeller().getId(),
                        t.getAmount(),
                        t.getPaymentType(),
                        t.getTransactionDate()
                ));
    }
}
