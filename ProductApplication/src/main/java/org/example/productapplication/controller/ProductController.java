package org.example.productapplication.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.example.productapplication.domain.Product;
import org.example.productapplication.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    public static final String PRODUCT_APP = "ProductApplication";
    private final ProductService productService;

    @SuppressWarnings("unused")
    public ResponseEntity<Product> handleServiceFallDown(Exception e) {
        return new ResponseEntity<>(null, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @GetMapping(value = "/byId")
    @CircuitBreaker(name = PRODUCT_APP, fallbackMethod = "handleServiceFallDown")
//    @Retry(name = PRODUCT_APP, fallbackMethod = "handleServiceFallDown")
    public ResponseEntity<Product> getAvailableProductById(@RequestParam String id) {
        return new ResponseEntity<>(productService.getAvailableProductById(id), HttpStatus.OK);
    }

    @GetMapping(value = "/bySku")
    @CircuitBreaker(name = PRODUCT_APP, fallbackMethod = "handleServiceFallDown")
//    @Retry(name = PRODUCT_APP, fallbackMethod = "handleServiceFallDown")
    public ResponseEntity<List<Product>> getAvailableProductsBySku(@RequestParam String sku) {
        return new ResponseEntity<>(productService.getAvailableProductsBySku(sku), HttpStatus.OK);
    }
}
