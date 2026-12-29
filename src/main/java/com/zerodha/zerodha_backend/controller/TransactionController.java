package com.zerodha.zerodha_backend.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.zerodha.zerodha_backend.entity.Portfolio;
import com.zerodha.zerodha_backend.entity.Transaction;
import com.zerodha.zerodha_backend.repository.PortfolioRepository;
import com.zerodha.zerodha_backend.repository.TransactionRepository;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PortfolioRepository portfolioRepository;

    // BUY Transaction
    @PostMapping("/add")
    public ResponseEntity<?> addTransaction(
            @RequestBody Transaction transaction) {

        if (transaction.getUserId() == null ||
            transaction.getStockName() == null ||
            transaction.getSymbol() == null ||
            transaction.getTransactionType() == null ||
            transaction.getQuantity() == null ||
            transaction.getPrice() == null) {

            return ResponseEntity.badRequest()
                    .body("All fields are required");
        }

        if (transaction.getQuantity() <= 0 ||
            transaction.getPrice() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Quantity and price must be greater than zero");
        }

        transaction.setTransactionDate(LocalDateTime.now());

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        return ResponseEntity.ok(savedTransaction);
    }

    // SELL Stock
    @PostMapping("/sell")
    @Transactional
    public ResponseEntity<?> sellStock(
            @RequestBody SellRequest request) {

        if (request.getUserId() == null ||
            request.getPortfolioId() == null ||
            request.getQuantity() == null ||
            request.getPrice() == null) {

            return ResponseEntity.badRequest()
                    .body("All fields are required");
        }

        if (request.getQuantity() <= 0 ||
            request.getPrice() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Quantity and price must be greater than zero");
        }

        Portfolio portfolio = portfolioRepository
                .findById(request.getPortfolioId())
                .orElse(null);

        if (portfolio == null) {
            return ResponseEntity.badRequest()
                    .body("Stock not found in portfolio");
        }

        if (!Objects.equals(
                portfolio.getUserId(), request.getUserId())) {

            return ResponseEntity.badRequest()
                    .body("This stock does not belong to this user");
        }

        if (request.getQuantity() > portfolio.getQuantity()) {
            return ResponseEntity.badRequest()
                    .body("You do not have enough shares to sell");
        }

        // Create SELL Transaction
        Transaction transaction = new Transaction();

        transaction.setUserId(request.getUserId());
        transaction.setStockName(portfolio.getStockName());
        transaction.setSymbol(portfolio.getSymbol());
        transaction.setTransactionType("SELL");
        transaction.setQuantity(request.getQuantity());
        transaction.setPrice(request.getPrice());
        transaction.setTransactionDate(LocalDateTime.now());

        // Reduce Portfolio Quantity
        int remainingQuantity =
                portfolio.getQuantity() - request.getQuantity();

        if (remainingQuantity == 0) {

            portfolioRepository.delete(portfolio);

        } else {

            portfolio.setQuantity(remainingQuantity);
            portfolioRepository.save(portfolio);
        }

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        return ResponseEntity.ok(savedTransaction);
    }

    // Request Body Class
    public static class SellRequest {

        private Long userId;
        private Long portfolioId;
        private Integer quantity;
        private Double price;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getPortfolioId() {
            return portfolioId;
        }

        public void setPortfolioId(Long portfolioId) {
            this.portfolioId = portfolioId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }
    }

    // Get Transaction History
    @GetMapping("/{userId}")
    public ResponseEntity<List<Transaction>> getTransactions(
            @PathVariable Long userId) {

        List<Transaction> transactions =
                transactionRepository
                .findByUserIdOrderByTransactionDateDesc(userId);

        return ResponseEntity.ok(transactions);
    }
}