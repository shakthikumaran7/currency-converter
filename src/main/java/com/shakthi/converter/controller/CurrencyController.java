package com.shakthi.converter.controller;


import com.shakthi.converter.dto.ConversionResponse;
import com.shakthi.converter.dto.ExchangeRateResponse;
import com.shakthi.converter.dto.HistoryResponse;
import com.shakthi.converter.entity.ConversionHistory;
import com.shakthi.converter.repository.ConversionHistoryRepository;
import com.shakthi.converter.service.CurrencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;


@RestController
public class CurrencyController {

    private final CurrencyService currencyService;

    private final ConversionHistoryRepository historyRepository;

    public CurrencyController(CurrencyService currencyService, ConversionHistoryRepository historyRepository){
        this.currencyService = currencyService;
        this.historyRepository = historyRepository;
    }


    @GetMapping("/convert")
    public ConversionResponse convert(@RequestParam String from, @RequestParam String to, @RequestParam double amount, @RequestAttribute("userId") Long userId){

        double rate = currencyService.getRate(from, to);

        double result = amount * rate;
        ConversionHistory history = new ConversionHistory(from, to, amount, rate, result, userId);
        historyRepository.save(history);
        return new ConversionResponse(from,to,amount,rate,result);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadCurrency(IllegalArgumentException e){
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @GetMapping("/history")
    public List<HistoryResponse> history(@RequestAttribute("userId") Long userId){
        List<HistoryResponse> responses = new ArrayList<>();
        for(ConversionHistory h : historyRepository.findByUserId(userId)){
            responses.add(new HistoryResponse(h.getFromCurrency(),h.getToCurrency(),h.getAmount(),h.getRate(),h.getResult(),h.getCreatedAt()));
        }
        return responses;
    }

    @GetMapping("/currencies")
    public List<String> currencies(){
        return currencyService.getCurrencies("USD");
    }
}
