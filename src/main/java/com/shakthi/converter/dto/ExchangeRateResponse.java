package com.shakthi.converter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExchangeRateResponse(String result, @JsonProperty("base_code") String baseCode,@JsonProperty("conversion_rates") Map<String, Double> conversionRates){}
