package com.shakthi.converter.dto;

import java.time.LocalDateTime;

public record HistoryResponse(String from, String to, double amount, double rate, double result, LocalDateTime createdAt) {


}
