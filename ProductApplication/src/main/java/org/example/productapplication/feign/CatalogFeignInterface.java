package org.example.productapplication.feign;

import org.example.productapplication.domain.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient("CATALOGAPPLICATION")
public interface CatalogFeignInterface {

    @GetMapping(value = "/api/v1/catalog/bySku")
    ResponseEntity<List<Product>> getProductsBySku(@RequestParam String sku);

    @GetMapping(value = "/api/v1/catalog/byId")
    ResponseEntity<Product> getProductByUniqueId(@RequestParam String id);
}
