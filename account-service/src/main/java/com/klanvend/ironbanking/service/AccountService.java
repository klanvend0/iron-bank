package com.klanvend.ironbanking.service;

import com.klanvend.ironbanking.dto.AccountCreateDTO;
import com.klanvend.ironbanking.dto.TransferMoneyRequestDTO;
import com.klanvend.ironbanking.model.Account;
import com.klanvend.ironbanking.repository.AccountRepository;
import com.klanvend.ironbanking.utils.IbanGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor

public class AccountService {


    private final AccountRepository accountRepository;
    private final IbanGenerator ibanGenerator;

    @Transactional
    public void transferMoney(TransferMoneyRequestDTO dto) {
        if (dto
                .fromIban()
                .equals(dto.toIban())) {
            throw new RuntimeException("Invalid from/to IBAN");
        }
        Account senderAccount = accountRepository
                .findByIban(dto.fromIban())
                .orElseThrow(RuntimeException::new);
        Account receiverAccount = accountRepository
                .findByIban(dto.toIban())
                .orElseThrow(
                        RuntimeException::new
                );
        // normally check currencies if different
        // need a service that converts according to the current rate.
        // but for now just expect them to be same..

        var newSenderBalance = senderAccount
                .getBalance()
                .subtract(dto.amount());
        if (newSenderBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        // maybe check if balance would go lower than 0 but probably get checked elsewhere
        senderAccount.setBalance(newSenderBalance);

        receiverAccount.setBalance(receiverAccount
                .getBalance()
                .add(dto.amount()));

        // probably no need to call repository save because method is transactional
        // jpa auto does it?


    }

    public Account createAccount(AccountCreateDTO dto) {
        var iban = ibanGenerator.generate(dto.userId(), dto.currency());
        var account = Account
                .builder()
                .balance(BigDecimal.ZERO)
                .iban(iban)
                .userId(dto.userId())
                .currency(dto.currency())
                .build();
        return accountRepository.save(account);
    }


    public Account getAccountById(Long id) {
        return accountRepository
                .findById(id)
                .orElse(null);
    }

    public Account getAccountByIban(String iban) {
        return accountRepository
                .findByIban(iban)
                .orElse(null);
    }
}
