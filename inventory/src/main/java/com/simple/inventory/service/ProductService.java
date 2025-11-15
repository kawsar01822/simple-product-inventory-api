package com.simple.inventory.service;

import com.simple.inventory.exception.InvalidSkuFormatException;
import com.simple.inventory.exception.ProductNotFoundException;
import com.simple.inventory.exception.SkuAlreadyExistsException;
import com.simple.inventory.model.Product;
import com.simple.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    private static final Pattern SKU_PATTERN = Pattern.compile("^SKU-[A-Za-z0-9]{8}$");

    public List<Product> findAll() {
        log.debug("Fetching all products");
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        log.debug("Searching product by id: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to find product with ID: {}", id);
                    return new ProductNotFoundException(id);
                });
    }

    @Transactional
    public Product create(Product product) {
        log.debug("Received request to create product: {}", product);
        validateSkuFormat(product.getSku());
        if (productRepository.existsBySku(product.getSku())) {
            log.warn("Attempt to create product with existing SKU: {}", product.getSku());
            throw new SkuAlreadyExistsException(product.getSku());
        }
        Product saved = productRepository.save(product);
        log.info("Product created with ID: {} and SKU: {}", saved.getId(), saved.getSku());
        return saved;
    }

    @Transactional
    public Product update(Long id, Product updated) {
        log.debug("Received request to update product with id {}: {}", id, updated);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to find product with ID: {}", id);
                    return new ProductNotFoundException(id);
                });

        // SKU cannot be changed
        if (updated.getSku() != null && !updated.getSku().equals(existing.getSku())) {
            log.warn("Attempt to change SKU from {} to {} for product id {}", existing.getSku(), updated.getSku(), id);
            throw new InvalidSkuFormatException("SKU of an existing product cannot be changed.");
        }

        // If sku present in updated (same as existing) validate its format too
        validateSkuFormat(existing.getSku());

        // copy other fields (do not copy id or sku)
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setQuantity(updated.getQuantity());
        existing.setStatus(updated.getStatus());

        Product saved = productRepository.save(existing);
        log.info("Product updated with ID: {} and SKU: {}", saved.getId(), saved.getSku());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        log.debug("Received request to delete product id: {}", id);
        if (!productRepository.existsById(id)) {
            log.warn("Failed to find product with ID: {}", id);
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Product deleted with ID: {}", id);
    }

    private void validateSkuFormat(String sku) {
        if (sku == null) {
            log.warn("SKU is null during validation");
            throw new InvalidSkuFormatException("SKU must not be null and must match format SKU-XXXXXXXX (8 alphanumeric).");
        }
        if (!SKU_PATTERN.matcher(sku).matches()) {
            log.warn("Invalid SKU format: {}", sku);
            throw new InvalidSkuFormatException("Invalid SKU format. Required: SKU- followed by 8 alphanumeric characters (e.g., SKU-A1B2C3D4).");
        }
    }
}
