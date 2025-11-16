package org.example.catalogapplication.controller;

import lombok.RequiredArgsConstructor;
import org.example.catalogapplication.domain.Product;
import org.example.catalogapplication.service.CatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping(value = "/bySku")
    public ResponseEntity<List<Product>> getProductsBySku(@RequestParam String sku) throws InterruptedException {
        Thread.sleep(5000);
        return new ResponseEntity<>(catalogService.getProductsBySku(sku), HttpStatus.OK);
    }

    @GetMapping(value = "/byId")
    public ResponseEntity<Product> getProductByUniqueId(@RequestParam String id) throws InterruptedException {
        Thread.sleep(5000);
        return new ResponseEntity<>(catalogService.getProductsByUniqueId(id), HttpStatus.OK);
    }
}
