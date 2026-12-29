package com.zerodha.zerodha_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zerodha.zerodha_backend.entity.Watchlist;
import com.zerodha.zerodha_backend.repository.WatchlistRepository;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class WatchlistController {

    @Autowired
    private WatchlistRepository watchlistRepository;

    // Get Watchlist
    @GetMapping("/{userId}")
    public List<Watchlist> getWatchlist(@PathVariable Long userId) {
        return watchlistRepository.findByUserId(userId);
    }

    // Add Stock
    @PostMapping("/add")
    public ResponseEntity<?> addToWatchlist(
            @RequestBody Watchlist watchlist) {

        if (watchlist.getUserId() == null ||
            watchlist.getStockName() == null ||
            watchlist.getSymbol() == null) {

            return ResponseEntity.badRequest()
                    .body("Required fields missing");
        }

        if (watchlistRepository.existsByUserIdAndSymbol(
                watchlist.getUserId(), watchlist.getSymbol())) {

            return ResponseEntity.badRequest()
                    .body("Stock already exists");
        }

        return ResponseEntity.ok(
                watchlistRepository.save(watchlist));
    }

    // Delete Stock
    @DeleteMapping({"/delete/{id}", "/{id}"})
    public ResponseEntity<?> deleteWatchlist(
            @PathVariable Long id) {

        if (!watchlistRepository.existsById(id)) {
            return ResponseEntity.status(404)
                    .body("Watchlist stock not found");
        }

        watchlistRepository.deleteById(id);

        return ResponseEntity.ok(
                "Stock removed successfully");
    }
}