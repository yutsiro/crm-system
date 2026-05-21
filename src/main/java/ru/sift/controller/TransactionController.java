package ru.sift.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.sift.dto.TransactionDTO;
import ru.sift.service.TransactionService;

@RestController
@RequestMapping("api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionDTO> createTransaction(@Valid @RequestBody TransactionDTO transaction) {
        TransactionDTO response = transactionService.createTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getTransaction(@PathVariable Long id) {
        TransactionDTO response = transactionService.getTransaction(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TransactionDTO>> getTransactions(Pageable pageable) {
        Page<TransactionDTO> responses = transactionService.getTransactions(pageable);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<Page<TransactionDTO>> getTransactionsBySeller(
            @PathVariable Long sellerId,
            Pageable pageable) {
        Page<TransactionDTO> responses = transactionService.getTransactionsBySeller(sellerId, pageable);
        return ResponseEntity.ok(responses);
    }
}
