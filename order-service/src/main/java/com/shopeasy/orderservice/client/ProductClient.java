package com.shopeasy.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component  // ← Like @Service but for utility/helper classes
public class ProductClient {

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${product.service.url}")  // ← Reads from application.properties
    private String productServiceUrl;
    // ↑ This means we can change the URL without touching code!

    // Call Product Service to get a product by ID
    public Map getProductById(Long productId) {
        return webClientBuilder
                .build()
                .get()  // HTTP GET
                .uri(productServiceUrl + "/products/" + productId)  // URL to call
                .retrieve()
                .bodyToMono(Map.class)  // Convert response to Map
                .block();  // Wait for response (synchronous)
        // In real world you'd handle errors here too
    }
}
