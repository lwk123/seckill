package com.seckill.product.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.seckill.product.mapper.ProductMapper;
import com.seckill.product.entity.Product;
import com.seckill.product.repository.SeckillProductRepository;
import com.seckill.product.exception.ProductNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyLong;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductMapper productMapper;
    
    @Mock
    private SeckillProductRepository seckillProductRepository;
    
    @InjectMocks
    private ProductService productService;

    @Test
    void getProductById_ShouldReturnProduct() {
        // Given
        Product mockProduct = new Product();
        mockProduct.setId(1L);
        when(productMapper.selectById(anyLong())).thenReturn(mockProduct);
        
        // When
        Product result = productService.getProductById(1L);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(productMapper).selectById(anyLong());
    }
    
    @Test
    void getProductById_ShouldThrowWhenProductNotFound() {
        // Given
        when(productMapper.selectById(anyLong())).thenReturn(null);
        
        // When & Then
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(1L));
    }
}