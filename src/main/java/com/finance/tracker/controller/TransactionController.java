package com.finance.tracker.controller;

import com.finance.tracker.model.Transaction;
import com.finance.tracker.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // GET - "/api/transactions" - Get All Transaction history
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions(
            @RequestParam(required = false) String type) {

        // Advanced endpoint: Filter by type if provided
        if (type != null && !type.isEmpty()) {
            List<Transaction> transactions = transactionService.getTransactionsByType(type);
            return new ResponseEntity<>(transactions, HttpStatus.OK);
        }

        List<Transaction> transactions = transactionService.getAllTransactions();
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    // GET - "/api/transactions/{id}" - Get a specific Transaction
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable String id) {
        Optional<Transaction> transaction = transactionService.getTransactionById(id);

        if (transaction.isPresent()) {
            return new ResponseEntity<>(transaction.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // POST - "/api/transactions" - Add a new transaction
    @PostMapping
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction transaction) {
        // Validate required fields
        if (transaction.getDescription() == null || transaction.getDescription().trim().isEmpty() ||
                transaction.getAmount() == null || transaction.getAmount() <= 0 ||
                transaction.getType() == null || transaction.getType().trim().isEmpty() ||
                transaction.getCategory() == null || transaction.getCategory().trim().isEmpty()) {

            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        // Validate transaction type
        String type = transaction.getType().toLowerCase();
        if (!type.equals("income") && !type.equals("expense")) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Transaction createdTransaction = transactionService.addTransaction(transaction);
        return new ResponseEntity<>(createdTransaction, HttpStatus.CREATED);
    }

    // DELETE - "/api/transactions/{id}" - Delete a specific Transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable String id) {
        boolean deleted = transactionService.deleteTransaction(id);

        if (deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Additional endpoints for better functionality
    @GetMapping("/balance")
    public ResponseEntity<Double> getTotalBalance() {
        Double balance = transactionService.getTotalBalance();
        return new ResponseEntity<>(balance, HttpStatus.OK);
    }

    @GetMapping("/type/{type}/total")
    public ResponseEntity<Double> getTotalByType(@PathVariable String type) {
        if (!type.equalsIgnoreCase("income") && !type.equalsIgnoreCase("expense")) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Double total = transactionService.getTotalByType(type);
        return new ResponseEntity<>(total, HttpStatus.OK);
    }
}