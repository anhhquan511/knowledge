package com.knowledge.patterns.facade;

import java.util.HashMap;
import java.util.Map;

public class InventoryService {

    private final Map<String, Integer> stockBySku = new HashMap<>();

    public void addStock(String sku, int quantity) {
        stockBySku.merge(sku, quantity, Integer::sum);
    }

    public int getAvailableStock(String sku) {
        return stockBySku.getOrDefault(sku, 0);
    }

    public boolean reserveStock(String sku, int quantity) {
        int available = getAvailableStock(sku);
        if (quantity <= 0 || available < quantity) {
            return false;
        }
        stockBySku.put(sku, available - quantity);
        return true;
    }

    public void releaseStock(String sku, int quantity) {
        stockBySku.merge(sku, quantity, Integer::sum);
    }
}
