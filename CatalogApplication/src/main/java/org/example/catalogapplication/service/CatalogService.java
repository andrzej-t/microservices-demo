package org.example.catalogapplication.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.example.catalogapplication.domain.Product;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class CatalogService {

    private static final String CATALOG_CSV = "jcpenney_com-ecommerce_sample.csv";

    private final List<Product> products;

    public CatalogService() {
        this.products = loadProducts();
    }

    public List<Product> getProductsBySku(String sku) {
        if (sku == null) {
            return Collections.emptyList();
        }
        return products.stream()
                .filter(product -> sku.equals(product.getSku()))
                .toList();
    }

    public Product getProductsByUniqueId(String id) {
        if (id == null) {
            return null;
        }
        return products.stream()
                .filter(product -> id.equals(product.getUniq_id()))
                .findAny()
                .orElse(null);
    }

    private List<Product> loadProducts() {
        try {
            ClassPathResource resource = new ClassPathResource(CATALOG_CSV);

            long linesCount;
            try (BufferedReader lineCounter =
                         new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
                linesCount = lineCounter.lines().count();
            }

            long initialCapacity = Math.max(0, linesCount - 1);
            List<Product> list = new ArrayList<>((int) initialCapacity);

            ClassPathResource parseResource = new ClassPathResource(CATALOG_CSV);
            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(parseResource.getInputStream()))) {

                Iterable<CSVRecord> records = CSVFormat.RFC4180.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .build()
                        .parse(reader);

                for (CSVRecord record : records) {
                    Product product = mapRecordToProduct(record);
                    list.add(product);
                }
            }

            return list;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load catalog CSV from classpath: " + CATALOG_CSV, e);
        }
    }

    private static Product mapRecordToProduct(CSVRecord record) {
        String uniq_id = record.get(0);
        String sku = record.get(1);
        String name_title = record.get(2);
        String description = record.get(3);
        String list_price = record.get(4);
        String sale_price = record.get(5);
        String category = record.get(6);
        String category_tree = record.get(7);
        String average_product_rating = record.get(8);
        String product_url = record.get(9);
        String product_image_urls = record.get(10);
        String brands = record.get(11);
        String total_number_reviews = record.get(12);
        String reviews = record.get(13);

        return new Product(
                uniq_id,
                sku,
                name_title,
                description,
                list_price,
                sale_price,
                category,
                category_tree,
                average_product_rating,
                product_url,
                product_image_urls,
                brands,
                total_number_reviews,
                reviews
        );
    }
}
