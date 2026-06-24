package org.example.product.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product.dto.InventoryResponse;
import org.example.product.dto.ProductResponse;
import org.example.product.dto.StockUpdateRequest;
import org.example.product.entity.Product;
import org.example.product.exception.InsufficientStockException;
import org.example.product.exception.ProductNotFoundException;
import org.example.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;

    public InventoryResponse getInventory(Long productId) {
        log.info("Fetching inventory for product ID: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        return mapToInventoryResponse(product);
    }

    @Transactional
    public InventoryResponse updateStock(Long productId, StockUpdateRequest request) {
        log.info("Updating stock for product ID: {} to quantity: {}", productId, request.getQuantity());
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        product.setStockQuantity(request.getQuantity());
        Product updatedProduct = productRepository.save(product);
        
        log.info("Stock updated successfully for product ID: {}", productId);
        return mapToInventoryResponse(updatedProduct);
    }

    @Transactional
    public InventoryResponse addStock(Long productId, StockUpdateRequest request) {
        log.info("Adding stock for product ID: {} - quantity: {}", productId, request.getQuantity());
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        product.setStockQuantity(product.getStockQuantity() + request.getQuantity());
        Product updatedProduct = productRepository.save(product);
        
        log.info("Stock added successfully for product ID: {}", productId);
        return mapToInventoryResponse(updatedProduct);
    }

    @Transactional
    public InventoryResponse reduceStock(Long productId, StockUpdateRequest request) {
        log.info("Reducing stock for product ID: {} - quantity: {}", productId, request.getQuantity());
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                productId, 
                request.getQuantity(), 
                product.getStockQuantity()
            );
        }
        
        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        Product updatedProduct = productRepository.save(product);
        
        log.info("Stock reduced successfully for product ID: {}", productId);
        return mapToInventoryResponse(updatedProduct);
    }

    @Transactional
    public boolean checkAndReserveStock(Long productId, Integer quantity) {
        log.info("Checking and reserving stock for product ID: {} - quantity: {}", productId, quantity);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        if (product.getStockQuantity() >= quantity) {
            product.setStockQuantity(product.getStockQuantity() - quantity);
            productRepository.save(product);
            log.info("Stock reserved successfully for product ID: {}", productId);
            return true;
        }
        
        log.warn("Insufficient stock for product ID: {}", productId);
        return false;
    }

    public List<InventoryResponse> getLowStockProducts() {
        log.info("Fetching low stock products");
        return productRepository.findLowStockProducts()
                .stream()
                .map(this::mapToInventoryResponse)
                .collect(Collectors.toList());
    }

    public boolean isStockAvailable(Long productId, Integer quantity) {
        log.info("Checking stock availability for product ID: {} - quantity: {}", productId, quantity);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        
        return product.getStockQuantity() >= quantity;
    }

    private InventoryResponse mapToInventoryResponse(Product product) {
        boolean isLowStock = product.getStockQuantity() <= product.getLowStockThreshold();
        boolean isOutOfStock = product.getStockQuantity() == 0;
        
        return InventoryResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .currentStock(product.getStockQuantity())
                .lowStockThreshold(product.getLowStockThreshold())
                .isLowStock(isLowStock)
                .isOutOfStock(isOutOfStock)
                .build();
    }
}
