package com.shakthi.converter.dto;

import java.util.HashMap;
import java.util.Map;

public record ConversionResponse(String from, String to, double amount, double rate, double result) {
}

