package com.session11_bai2.model;


public class ProductResponse {
    private String id;
    private String name;
    private int stockQuantity;
    private String message;

    public ProductResponse(String id, String name, int stockQuantity, String message) {
        this.id = id;
        this.name = name;
        this.stockQuantity = stockQuantity;
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ProductResponse{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", message='" + message + '\'' +
                '}';
    }
}
