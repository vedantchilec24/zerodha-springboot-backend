package com.zerodha.zerodha_backend.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zerodha.zerodha_backend.entity.Portfolio;
import com.zerodha.zerodha_backend.repository.PortfolioRepository;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class PortfolioController {

    @Autowired
    private PortfolioRepository portfolioRepository;

    // Get Portfolio
    @GetMapping("/{userId}")
    public ResponseEntity<List<Portfolio>> getPortfolio(
            @PathVariable Long userId) {

        List<Portfolio> portfolio =
                portfolioRepository.findByUserId(userId);

        return ResponseEntity.ok(portfolio);
    }

    // Add Stock
    @PostMapping("/add")
    public ResponseEntity<?> addStock(
            @RequestBody Portfolio portfolio) {

        if (portfolio.getUserId() == null ||
            portfolio.getStockName() == null ||
            portfolio.getStockName().isBlank() ||
            portfolio.getSymbol() == null ||
            portfolio.getSymbol().isBlank() ||
            portfolio.getQuantity() == null ||
            portfolio.getAveragePrice() == null ||
            portfolio.getQuantity() <= 0 ||
            portfolio.getAveragePrice().signum() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Please provide valid portfolio details");
        }

        portfolio.setId(null);
        portfolio.setCreatedAt(LocalDateTime.now());

        Portfolio savedPortfolio =
                portfolioRepository.save(portfolio);

        return ResponseEntity.ok(savedPortfolio);
    }

    // Update Stock
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateStock(
            @PathVariable Long id,
            @RequestBody Portfolio updatedPortfolio) {

        Optional<Portfolio> existingPortfolio =
                portfolioRepository.findById(id);

        if (existingPortfolio.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (updatedPortfolio.getStockName() == null ||
            updatedPortfolio.getStockName().isBlank() ||
            updatedPortfolio.getSymbol() == null ||
            updatedPortfolio.getSymbol().isBlank() ||
            updatedPortfolio.getQuantity() == null ||
            updatedPortfolio.getAveragePrice() == null ||
            updatedPortfolio.getQuantity() <= 0 ||
            updatedPortfolio.getAveragePrice().signum() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Please provide valid stock details");
        }

        Portfolio portfolio = existingPortfolio.get();

        portfolio.setStockName(updatedPortfolio.getStockName());
        portfolio.setSymbol(updatedPortfolio.getSymbol());
        portfolio.setQuantity(updatedPortfolio.getQuantity());
        portfolio.setAveragePrice(updatedPortfolio.getAveragePrice());

        Portfolio savedPortfolio =
                portfolioRepository.save(portfolio);

        return ResponseEntity.ok(savedPortfolio);
    }

    // Delete Stock
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteStock(
            @PathVariable Long id) {

        if (!portfolioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        portfolioRepository.deleteById(id);

        return ResponseEntity.ok("Stock deleted successfully!");
    }
}