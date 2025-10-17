package dev.ahmed.nanoerp.controller;

import static dev.ahmed.nanoerp.constants.ApiConstants.*;

import dev.ahmed.nanoerp.service.ProductsService;
import dev.ahmed.nanoerp.dto.ProductRequest;
import dev.ahmed.nanoerp.dto.ProductResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping(PRODUCT_BASE)
public class ProductsController {

    private final ProductsService productsService;

    public ProductsController(ProductsService productsService) {
        this.productsService = productsService;
    }

    @GetMapping(PRODUCT_LIST)
    public List<ProductResponse> getAllProducts(@PathVariable Long storeId){
        return productsService.getAllProducts(storeId);
    }

    @PostMapping(PRODUCT_CREATE)
    public ResponseEntity<ProductResponse> createProduct(@PathVariable Long storeId, @RequestBody ProductRequest request) {
        ProductResponse productResponse = productsService.createProduct(request, storeId);
        return ResponseEntity.ok(productResponse);
    }

    @PatchMapping(PRODUCT_EDIT)
    public ResponseEntity<ProductResponse> editProduct(@PathVariable Long storeId, @PathVariable Long productId, @RequestBody ProductRequest request) {
        ProductResponse product = productsService.editProduct(storeId, productId, request);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping(PRODUCT_DELETE)
    public ResponseEntity<Void> deleteProduct(@PathVariable Long storeId, @PathVariable Long productId) {
        productsService.deleteproduct(storeId, productId);
        return ResponseEntity.noContent().build();
    }
    

    
    
}
