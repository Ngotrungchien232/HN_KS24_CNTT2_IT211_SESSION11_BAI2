package com.session11_bai2.controller;

import com.session11_bai2.ProductService;
import com.session11_bai2.model.ProductResponse;


public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public ProductResponse updateStock(String productId, int quantityChange) {
        try {
            int newStock = productService.updateStock(productId, quantityChange);
            return new ProductResponse(
                productId,
                "",
                newStock,
                "Cap nhat ton kho thanh cong. So luong moi: " + newStock
            );
        } catch (IllegalArgumentException e) {
            return new ProductResponse(
                productId,
                "",
                0,
                "Loi: " + e.getMessage()
            );
        }
    }

    public ProductResponse handleError(String productId, String errorMessage) {
        return new ProductResponse(productId, "", 0, "Loi: " + errorMessage);
    }
}
