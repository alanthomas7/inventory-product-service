package org.example.product.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.product.dto.InventoryResponse;
import org.example.product.dto.StockUpdateRequest;
import org.example.product.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Management", description = "APIs for managing product inventory")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory for a product", description = "Retrieve current inventory status for a product")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable Long productId) {
        InventoryResponse response = inventoryService.getInventory(productId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update stock quantity", description = "Admin only - Set stock quantity to a specific value")
    public ResponseEntity<InventoryResponse> updateStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockUpdateRequest request) {
        InventoryResponse response = inventoryService.updateStock(productId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{productId}/add")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add stock", description = "Admin only - Add stock to existing inventory")
    public ResponseEntity<InventoryResponse> addStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockUpdateRequest request) {
        InventoryResponse response = inventoryService.addStock(productId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{productId}/reduce")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reduce stock", description = "Admin only - Reduce stock from inventory")
    public ResponseEntity<InventoryResponse> reduceStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockUpdateRequest request) {
        InventoryResponse response = inventoryService.reduceStock(productId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get low stock products", description = "Admin only - Retrieve all products with low stock")
    public ResponseEntity<List<InventoryResponse>> getLowStockProducts() {
        List<InventoryResponse> response = inventoryService.getLowStockProducts();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}/check")
    @Operation(summary = "Check stock availability", description = "Check if sufficient stock is available")
    public ResponseEntity<Map<String, Object>> checkStockAvailability(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        boolean available = inventoryService.isStockAvailable(productId, quantity);
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "requestedQuantity", quantity,
                "available", available
        ));
    }
}
