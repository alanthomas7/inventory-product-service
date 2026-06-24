package org.example.product.service;

import org.example.product.dto.InventoryResponse;
import org.example.product.dto.StockUpdateRequest;
import org.example.product.entity.Product;
import org.example.product.exception.InsufficientStockException;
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
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product testProduct;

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
    }

    @Test
    void getInventory_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        InventoryResponse response = inventoryService.getInventory(1L);

        assertNotNull(response);
        assertEquals(1L, response.getProductId());
        assertEquals("Test Product", response.getProductName());
        assertEquals(100, response.getCurrentStock());
        assertEquals(10, response.getLowStockThreshold());
        assertFalse(response.getIsLowStock());
        assertFalse(response.getIsOutOfStock());
    }

    @Test
    void getInventory_ThrowsException_WhenProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, 
                () -> inventoryService.getInventory(1L));
    }

    @Test
    void updateStock_Success() {
        StockUpdateRequest request = new StockUpdateRequest(50);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        InventoryResponse response = inventoryService.updateStock(1L, request);

        assertNotNull(response);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void addStock_Success() {
        StockUpdateRequest request = new StockUpdateRequest(20);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        InventoryResponse response = inventoryService.addStock(1L, request);

        assertNotNull(response);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void reduceStock_Success() {
        StockUpdateRequest request = new StockUpdateRequest(20);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        InventoryResponse response = inventoryService.reduceStock(1L, request);

        assertNotNull(response);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void reduceStock_ThrowsException_WhenInsufficientStock() {
        StockUpdateRequest request = new StockUpdateRequest(150);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        assertThrows(InsufficientStockException.class, 
                () -> inventoryService.reduceStock(1L, request));
        
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void checkAndReserveStock_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        boolean result = inventoryService.checkAndReserveStock(1L, 50);

        assertTrue(result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void checkAndReserveStock_Fails_WhenInsufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        boolean result = inventoryService.checkAndReserveStock(1L, 150);

        assertFalse(result);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getLowStockProducts_Success() {
        Product lowStockProduct = Product.builder()
                .id(2L)
                .name("Low Stock Product")
                .stockQuantity(5)
                .lowStockThreshold(10)
                .active(true)
                .build();

        List<Product> lowStockProducts = Arrays.asList(lowStockProduct);
        when(productRepository.findLowStockProducts()).thenReturn(lowStockProducts);

        List<InventoryResponse> responses = inventoryService.getLowStockProducts();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getIsLowStock());
    }

    @Test
    void isStockAvailable_ReturnsTrue_WhenSufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        boolean available = inventoryService.isStockAvailable(1L, 50);

        assertTrue(available);
    }

    @Test
    void isStockAvailable_ReturnsFalse_WhenInsufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        boolean available = inventoryService.isStockAvailable(1L, 150);

        assertFalse(available);
    }
}
