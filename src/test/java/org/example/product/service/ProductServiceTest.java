package org.example.product.service;

import org.example.product.dto.ProductRequest;
import org.example.product.dto.ProductResponse;
import org.example.product.entity.Product;
import org.example.product.exception.ProductAlreadyExistsException;
import org.example.product.exception.ProductNotFoundException;
import org.example.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductRequest testRequest;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .stockQuantity(100)
                .lowStockThreshold(10)
                .category("Electronics")
                .sku("TEST-001")
                .active(true)
                .build();

        testRequest = ProductRequest.builder()
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .stockQuantity(100)
                .lowStockThreshold(10)
                .category("Electronics")
                .sku("TEST-001")
                .build();
    }

    @Test
    void createProduct_Success() {
        when(productRepository.existsByName(anyString())).thenReturn(false);
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        ProductResponse response = productService.createProduct(testRequest);

        assertNotNull(response);
        assertEquals("Test Product", response.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_ThrowsException_WhenNameExists() {
        when(productRepository.existsByName(anyString())).thenReturn(true);

        assertThrows(ProductAlreadyExistsException.class, 
                () -> productService.createProduct(testRequest));
        
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void createProduct_ThrowsException_WhenSkuExists() {
        when(productRepository.existsByName(anyString())).thenReturn(false);
        when(productRepository.existsBySku(anyString())).thenReturn(true);

        assertThrows(ProductAlreadyExistsException.class, 
                () -> productService.createProduct(testRequest));
        
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        ProductResponse response = productService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Product", response.getName());
    }

    @Test
    void getProductById_ThrowsException_WhenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, 
                () -> productService.getProductById(1L));
    }

    @Test
    void getAllProducts_Success() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findAll()).thenReturn(products);

        List<ProductResponse> responses = productService.getAllProducts();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Test Product", responses.get(0).getName());
    }

    @Test
    void updateProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        ProductResponse response = productService.updateProduct(1L, testRequest);

        assertNotNull(response);
        assertEquals("Test Product", response.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProduct_ThrowsException_WhenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, 
                () -> productService.updateProduct(1L, testRequest));
    }

    @Test
    void deleteProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.deleteProduct(1L);

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void searchProducts_Success() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.searchProducts(anyString())).thenReturn(products);

        List<ProductResponse> responses = productService.searchProducts("test");

        assertNotNull(responses);
        assertEquals(1, responses.size());
    }

    @Test
    void getProductsByCategory_Success() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findByCategory("Electronics")).thenReturn(products);

        List<ProductResponse> responses = productService.getProductsByCategory("Electronics");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Electronics", responses.get(0).getCategory());
    }
}
