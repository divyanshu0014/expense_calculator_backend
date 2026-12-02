package com.basic.expensecalculatorbackend.controller.transactionsController;


import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionFilterRequest;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionRequest;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionResponse;
import com.basic.expensecalculatorbackend.services.TransactionServices.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionsController {

    private final TransactionService transactionService;

    public TransactionsController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping()
    public ResponseEntity<TransactionResponse> addTransaction(@Valid @RequestBody TransactionRequest transactionRequest) {
        return new ResponseEntity<>(
                transactionService.addTransaction(transactionRequest),
                HttpStatus.CREATED
        );
    }

    @GetMapping(value = "/cycle/{cycleId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByCycleId(@PathVariable Long cycleId, @ModelAttribute TransactionFilterRequest filterRequest) {
        return new ResponseEntity<>(
                transactionService.getTransactionsByCycleId(cycleId, filterRequest),
                HttpStatus.OK
        );
    }

    @GetMapping(value = "/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long transactionId) {
        return new ResponseEntity<>(
                transactionService.getTransactionById(transactionId),
                HttpStatus.OK
        );
    }

    @PutMapping(value = "/{transactionId}")
    public ResponseEntity<TransactionResponse> updateTransactionById(
            @PathVariable Long transactionId,
            @Valid @RequestBody TransactionRequest transactionRequest) {
        return new ResponseEntity<>(
                transactionService.updateTransactionById(transactionId, transactionRequest),
                HttpStatus.OK
        );
    }

    @DeleteMapping(value = "/{transactionId}")
    public ResponseEntity<Void> deleteTransactionById(@PathVariable Long transactionId) {
        transactionService.deleteTransactionById(transactionId);
        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }

}
