package org.example.productapplication.service;

import lombok.extern.slf4j.Slf4j;
import org.example.productapplication.domain.Product;
import org.example.productapplication.feign.CatalogFeignInterface;
import org.example.productapplication.feign.InventoryFeignInterface;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@Slf4j
public class ProductService {

    private final CatalogFeignInterface catalogFeignInterface;
    private final InventoryFeignInterface inventoryFeignInterface;

    public ProductService(CatalogFeignInterface catalogFeignInterface, InventoryFeignInterface inventoryFeignInterface) {
        this.catalogFeignInterface = catalogFeignInterface;
        this.inventoryFeignInterface = inventoryFeignInterface;
    }

    private Optional<Product> getProductById(String id) {
        Product product = catalogFeignInterface.getProductByUniqueId(id).getBody();

        return Optional.ofNullable(product);
    }

    private List<Product> getProductsBySku(String sku) {
        return catalogFeignInterface.getProductsBySku(sku).getBody();
    }

    private Map<String, Boolean> checkAvailability(List<String> ids) {
        return inventoryFeignInterface.getInventory(ids).getBody();
    }

    public Product getAvailableProductById(String id) {
        Optional<Product> product = getProductById(id);

        if (product.isPresent() && checkAvailability(List.of(id)).get(id).equals(true)) {
            return product.get();
        } else {
            return null;
        }
    }

    public List<Product> getAvailableProductsBySku(String sku) {
        List<Product> products = getProductsBySku(sku);
        List<String> ids = products.stream().map(Product::getUniq_id).toList();
        Map<String, Boolean> availability = checkAvailability(ids);

        return products.stream().filter(product -> availability.get(product.getUniq_id()).equals(true)).toList();
    }
}
