package com.smarthospital.pharmacy.pattern;

/** Observer pattern for stock level alerts. */
public interface StockObserver {
    void onLowStock(String sku, String name, int currentStock, int reorderLevel);
}
