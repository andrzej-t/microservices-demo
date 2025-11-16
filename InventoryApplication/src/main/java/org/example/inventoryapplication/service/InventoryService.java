package org.example.inventoryapplication.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;


@Service
public class InventoryService {

    private final Map<String, Boolean> inventory;

    public InventoryService() {
        this.inventory = importInventory();
    }

    private Map<String, Boolean> importInventory() {
        try {
            ClassPathResource resource =
                    new ClassPathResource("jcpenney_com-ecommerce_sample.csv");

            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(resource.getInputStream()))) {

                Iterable<CSVRecord> records = CSVFormat.RFC4180.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .build()
                        .parse(reader);

                Map<String, Boolean> map = new HashMap<>();
                Random random = new Random();

                for (CSVRecord record : records) {
                    String uniqueId = record.get(0);
                    map.put(uniqueId, random.nextBoolean());
                }

                return map;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load inventory CSV from classpath", e);
        }
    }

    public Map<String, Boolean> getInventoryById(List<String> ids) {
        Map<String, Boolean> resultMap = new HashMap<>();
        ids.forEach(id -> Optional.ofNullable(inventory.get(id))
                .ifPresent(value -> resultMap.put(id, value)));
        return resultMap;
    }
}
