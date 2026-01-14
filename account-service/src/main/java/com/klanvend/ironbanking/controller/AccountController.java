package com.klanvend.ironbanking.controller;

import com.klanvend.ironbanking.dto.AccountCreateDTO;
import com.klanvend.ironbanking.dto.TransferMoneyRequestDTO;
import com.klanvend.ironbanking.model.Account;
import com.klanvend.ironbanking.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Validated
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public Account createAccount(@Valid @RequestBody AccountCreateDTO accountCreateDTO) {
        return accountService.createAccount(accountCreateDTO);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Boolean> transferMoney(@Valid @RequestBody TransferMoneyRequestDTO transferMoneyRequestDTO) {
        accountService.transferMoney(transferMoneyRequestDTO);
        // probably need a response dto aswell but dont know what to return for now.
        // response entity expects non primitives so just used Boolean instead of boolean
        // chezy way to achieve success...
        return ResponseEntity
                .ok()
                .body(true);
    }

    @GetMapping("/{id}")
    public Account getAccount(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    @GetMapping("/by-iban/{iban}")
    public Account getAccountByIban(@PathVariable String iban) {
        return accountService.getAccountByIban(iban);
    }
}
