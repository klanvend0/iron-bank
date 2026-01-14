package com.klanvend.transactionservice.service;

import com.klanvend.transactionservice.dto.CreateTransactionDTO;
import com.klanvend.transactionservice.dto.TransferMoneyRequestDTO;
import com.klanvend.transactionservice.model.Transaction;
import com.klanvend.transactionservice.model.TransactionStatusEnum;
import com.klanvend.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${services.account.url}")
    private String transactionsServiceBaseUrl;

    public Transaction createTransaction(CreateTransactionDTO createTransactionDTO) {
        var newTransaction = Transaction
                .builder()
                .amount(createTransactionDTO.amount())
                .currency(createTransactionDTO.currency())
                .fromIban(createTransactionDTO.fromIban())
                .toIban(createTransactionDTO.toIban())
                .description(createTransactionDTO.description())
                .status(TransactionStatusEnum.PENDING)
                .build();
        var transaction = transactionRepository.save(newTransaction);
        // in a big app this would be queued to some service and this method would ended here.

        // request accounts service to make the actual transfer
        try {
            restClient
                    .post()
                    .uri(
                            transactionsServiceBaseUrl + "/api/v1/accounts/transfer"
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(
                            new TransferMoneyRequestDTO(
                                    createTransactionDTO.fromIban(),
                                    createTransactionDTO.toIban(),
                                    createTransactionDTO.amount(),
                                    createTransactionDTO.currency()
                            )
                    )
                    .retrieve()
                    .toBodilessEntity();
            transaction.setStatus(TransactionStatusEnum.COMPLETED);
        } catch (Exception e) {
            transaction.setStatus(TransactionStatusEnum.ERROR);
        }
        // update transaction status to reflect updates (could be error could be completed)
        return transactionRepository.save(transaction);
    }

    public Transaction getTransactionById(Long transactionId) {
        return transactionRepository
                .findById(transactionId)
                .orElse(null);
    }
}
