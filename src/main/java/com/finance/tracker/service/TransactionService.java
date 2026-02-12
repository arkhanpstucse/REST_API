package com.finance.tracker.service;

import com.finance.tracker.model.Transaction;
import com.finance.tracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Transaction> getTransactionById(String id) {
        return transactionRepository.findById(id);
    }

    public Transaction addTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public boolean deleteTransaction(String id) {
        return transactionRepository.deleteById(id);
    }

    public List<Transaction> getTransactionsByType(String type) {
        return transactionRepository.findByType(type).stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }

    // Additional useful methods using Stream API
    public Double getTotalBalance() {
        return transactionRepository.findAll().stream()
                .mapToDouble(transaction -> {
                    if (transaction.getType().equalsIgnoreCase("income")) {
                        return transaction.getAmount();
                    } else {
                        return -transaction.getAmount();
                    }
                })
                .sum();
    }

    public Double getTotalByType(String type) {
        return transactionRepository.findByType(type).stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public List<Transaction> getTransactionsByCategory(String category) {
        return transactionRepository.findAll().stream()
                .filter(transaction -> transaction.getCategory().equalsIgnoreCase(category))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }
}