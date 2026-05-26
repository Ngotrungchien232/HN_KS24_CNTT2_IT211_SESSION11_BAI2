package com.session11_bai2;

import java.util.Optional;


public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int updateStock(String productId, int quantityChange) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("San pham khong ton tai voi ID: " + productId);
        }

        Product product = productOpt.get();
        int currentStock = product.getStockQuantity();
        int newStock = currentStock + quantityChange;

        if (newStock < 0) {
            throw new IllegalArgumentException("Ton kho khong duoc am");
        }

        product.setStockQuantity(newStock);
        productRepository.save(product);

        return newStock;
    }
}

