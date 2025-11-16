package org.example.inventoryapplication.controller;

import lombok.RequiredArgsConstructor;
import org.example.inventoryapplication.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Boolean>> getInventory(@RequestBody List<String> ids) throws InterruptedException {
        Thread.sleep(5000);
        return new ResponseEntity<>(inventoryService.getInventoryById(ids), HttpStatus.OK);
    }
}
