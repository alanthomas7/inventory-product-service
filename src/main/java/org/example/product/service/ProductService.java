package org.example.product.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product.dto.*;
import org.example.product.entity.Product;
import org.example.product.exception.InsufficientStockException;
import org.example.product.exception.ProductAlreadyExistsException;
import org.example.product.exception.ProductNotFoundException;
import org.example.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product: {}", request.getName());

        if (productRepository.existsByName(request.getName())) {
            throw new ProductAlreadyExistsException("Product with name '" + request.getName() + "' already exists");
        }

        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new ProductAlreadyExistsException("Product with SKU '" + request.getSku() + "' already exists");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .lowStockThreshold(request.getLowStockThreshold())
                .category(request.getCategory())
                .sku(request.getSku())
                .active(true)
                .currency(request.getCurrency())
                .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return mapToResponse(savedProduct);
    }

    public ProductResponse getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return mapToResponse(product);
    }

    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getActiveProducts() {
        log.info("Fetching active products");
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        return productRepository.findByCategory(category)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> searchProducts(String keyword) {
        log.info("Searching products with keyword: {}", keyword);
        return productRepository.searchProducts(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (!product.getName().equals(request.getName()) && 
            productRepository.existsByName(request.getName())) {
            throw new ProductAlreadyExistsException("Product with name '" + request.getName() + "' already exists");
        }

        if (request.getSku() != null && 
            !request.getSku().equals(product.getSku()) && 
            productRepository.existsBySku(request.getSku())) {
            throw new ProductAlreadyExistsException("Product with SKU '" + request.getSku() + "' already exists");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setLowStockThreshold(request.getLowStockThreshold());
        product.setCategory(request.getCategory());
        product.setSku(request.getSku());
        product.setCurrency(request.getCurrency());

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", id);

        return mapToResponse(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        
        product.setActive(false);
        productRepository.save(product);
        log.info("Product soft deleted: {}", id);
    }

    @Transactional
    public void hardDeleteProduct(Long id) {
        log.info("Hard deleting product with ID: {}", id);
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Product hard deleted: {}", id);
    }

    private ProductResponse mapToResponse(Product product) {
        boolean isLowStock = product.getStockQuantity() <= product.getLowStockThreshold();
        
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .lowStockThreshold(product.getLowStockThreshold())
                .category(product.getCategory())
                .sku(product.getSku())
                .active(product.getActive())
                .lowStock(isLowStock)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .currency(product.getCurrency())
                .build();
    }
}
