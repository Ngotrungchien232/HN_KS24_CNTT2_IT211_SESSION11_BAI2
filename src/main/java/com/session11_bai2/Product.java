package com.session11_bai2;

public class Product {
    private String id;
    private int stockQuantity;

    public Product(String id, int stockQuantity) {
        this.id = id;
        this.stockQuantity = stockQuantity;
    }

    public String getId() {
        return id;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", stockQuantity=" + stockQuantity +
                '}';
    }
}

