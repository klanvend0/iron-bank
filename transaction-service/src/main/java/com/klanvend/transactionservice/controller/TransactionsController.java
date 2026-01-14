package com.klanvend.transactionservice.controller;

import com.klanvend.transactionservice.dto.CreateTransactionDTO;
import com.klanvend.transactionservice.model.Transaction;
import com.klanvend.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionsController {

    private final TransactionService transactionService;

    @PostMapping
    public Transaction sendTransaction(@Valid @RequestBody CreateTransactionDTO createTransactionDTO) {
        return transactionService.createTransaction(createTransactionDTO);
    }

    @GetMapping("/{id}")
    public Transaction getTransaction(@PathVariable Long id) {
        return transactionService.getTransactionById(id);
    }

}
