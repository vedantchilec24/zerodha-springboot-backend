package com.zerodha.zerodha_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zerodha.zerodha_backend.service.MarketDataService;

@RestController
@RequestMapping("/api/market")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class MarketDataController {

    @Autowired
    private MarketDataService marketDataService;

    @GetMapping("/price/{symbol}")
    public ResponseEntity<?> getStockPrice(@PathVariable String symbol) {

        try {
            return ResponseEntity.ok(
                marketDataService.getStockPrice(symbol)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Unable to fetch stock price");
        }
    }
}