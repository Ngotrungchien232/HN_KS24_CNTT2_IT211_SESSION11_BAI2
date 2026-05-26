package com.session11_bai2.repository;

import com.session11_bai2.Product;
import com.session11_bai2.ProductRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class ProductRepositoryImpl implements ProductRepository {

    private final Map<String, Product> productStore = new HashMap<>();

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(productStore.get(id));
    }

    @Override
    public Product save(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("San pham va ID khong duoc null");
        }
        productStore.put(product.getId(), product);
        return product;
    }


    public Map<String, Product> getProductStore() {
        return productStore;
    }
}