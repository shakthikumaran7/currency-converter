package com.shakthi.converter.service;

import com.shakthi.converter.dto.ExchangeRateResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class CurrencyService {

    @Value("${exchange.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private ExchangeRateResponse fetchRates(String base){
        try{
            String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/" + base;
            return restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(ExchangeRateResponse.class);
        }catch (HttpClientErrorException.NotFound e){
            throw new IllegalArgumentException("Unsupported currency :" + base);
        }
    }

    public double getRate(String from, String to){


        ExchangeRateResponse response = fetchRates(from);

        Double rate = response.conversionRates().get(to);

        if(rate == null){
            throw new IllegalArgumentException("Unsupported currency: " + to);
        }
        return rate;

        //return response.conversionRates().get(to);
    }

    public List<String> getCurrencies(String from){
        ExchangeRateResponse response = fetchRates(from);
        List<String> codes = new ArrayList<>(response.conversionRates().keySet());
        Collections.sort(codes);
        return codes;

    }
}
