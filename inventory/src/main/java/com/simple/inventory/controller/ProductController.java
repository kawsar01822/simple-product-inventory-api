package com.simple.inventory.controller;

import com.simple.inventory.model.Product;
import com.simple.inventory.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@Valid @RequestBody Product product) {
        log.debug("Received request to create product via controller: {}", product);
        return productService.create(product);
    }

    @GetMapping("/")
    public List<Product> getAllProducts() {
        log.debug("Received request to get all products");
        return productService.findAll();
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        log.debug("Received request to get product with id: {}", id);
        return productService.findById(id);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        log.debug("Received request to update product with id {}: {}", id, product);
        return productService.update(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        log.debug("Received request to delete product with id: {}", id);
        productService.delete(id);
    }
}
