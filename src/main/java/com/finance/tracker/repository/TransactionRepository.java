package com.finance.tracker.repository;

import com.finance.tracker.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class TransactionRepository {
    private final List<Transaction> transactions = new CopyOnWriteArrayList<>();

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    public Optional<Transaction> findById(String id) {
        return transactions.stream()
                .filter(transaction -> transaction.getId().equals(id))
                .findFirst();
    }

    public Transaction save(Transaction transaction) {
        transactions.add(transaction);
        return transaction;
    }

    public boolean deleteById(String id) {
        return transactions.removeIf(transaction -> transaction.getId().equals(id));
    }

    public List<Transaction> findByType(String type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType().equalsIgnoreCase(type))
                .toList();
    }
}