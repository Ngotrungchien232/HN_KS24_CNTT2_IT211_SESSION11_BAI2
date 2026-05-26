package com.session11_bai2.service;

import com.session11_bai2.Product;
import com.session11_bai2.ProductRepository;
import com.session11_bai2.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - Kiem thu quan ly ton kho")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("TC1: Them so luong hop le vao san pham hien co")
    void testAddStockQuantity_ValidQuantity_Success() {
        String productId = "PROD-001";
        Product product = new Product(productId, 100);
        int quantityToAdd = 50;

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        int result = productService.updateStock(productId, quantityToAdd);

        assertThat(result).isEqualTo(150);
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(product);
        assertThat(product.getStockQuantity()).isEqualTo(150);
    }

    @Test
    @DisplayName("TC2: Tru so luong hop le tu san pham hien co")
    void testReduceStockQuantity_ValidQuantity_Success() {
        String productId = "PROD-002";
        Product product = new Product(productId, 100);
        int quantityToReduce = -30;

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        int result = productService.updateStock(productId, quantityToReduce);

        assertThat(result).isEqualTo(70);
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(product);
        assertThat(product.getStockQuantity()).isEqualTo(70);
    }

    @Test
    @DisplayName("TC3: Co gag tru so luong lon hon ton kho hien co")
    void testReduceStockQuantity_ExceedsAvailableStock_ThrowsException() {
        String productId = "PROD-003";
        Product product = new Product(productId, 50);
        int quantityToReduce = -100;

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock(productId, quantityToReduce))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Ton kho khong duoc am");

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC4: Cap nhat ton kho cho san pham khong ton tai")
    void testUpdateStock_ProductNotFound_ThrowsException() {
        String nonExistentProductId = "PROD-NOT-FOUND";

        when(productRepository.findById(nonExistentProductId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock(nonExistentProductId, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("San pham khong ton tai voi ID: " + nonExistentProductId);

        verify(productRepository, times(1)).findById(nonExistentProductId);
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC5: Kiem tra phuong thuc save duoc goi sau cap nhat")
    void testUpdateStock_SaveCalled_WithCorrectProduct() {
        String productId = "PROD-005";
        Product product = new Product(productId, 100);
        int quantityChange = 25;

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        productService.updateStock(productId, quantityChange);

        verify(productRepository).save(argThat(p -> 
            p.getId().equals(productId) && p.getStockQuantity() == 125
        ));
    }

    @Test
    @DisplayName("TC6: Tru het ton kho ton kho = 0")
    void testReduceStock_ExactlyToZero_Success() {
        String productId = "PROD-006";
        Product product = new Product(productId, 100);
        int quantityToReduce = -100;

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenReturn(product);

        int result = productService.updateStock(productId, quantityToReduce);

        assertThat(result).isZero();
        verify(productRepository).save(product);

        assertThat(product.getStockQuantity()).isZero();
    }
}
