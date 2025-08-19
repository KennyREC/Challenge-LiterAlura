package com.alura.literalura.service;

import com.alura.literalura.dto.GutendexBookDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class GutendexService {
    private final RestTemplate restTemplate = new RestTemplate();
    private static final String API_URL = "https://gutendex.com/books?search=";

    public List<GutendexBookDTO> searchBooks(String query) {
        String response = restTemplate.getForObject(API_URL + query, String.class);
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(response);
            return Arrays.asList(mapper.readValue(
                    root.get("results").toString(),
                    GutendexBookDTO[].class
            ));
        } catch (Exception e) {
            throw new RuntimeException("Error parsing API response", e);
        }
    }
}
