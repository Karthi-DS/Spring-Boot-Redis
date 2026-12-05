
package com.karthi.product.service;

import com.karthi.product.dto.ProductRequestDto;
import com.karthi.product.dto.ProductResponseDto;
import com.karthi.product.model.ProductModel;
import com.karthi.product.dao.ProductDao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Slf4j
public class ProductService {

    private final ProductDao productRepository;

    public ProductService(ProductDao productRepository) {
        this.productRepository = productRepository;
    }

    // Simulate a slow database operation
    private void simulateSlowDbCall() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Database operation interrupted", e
            );
        }
    }

    // CREATE
    public ProductResponseDto createProduct(ProductRequestDto Dto) {

        log.info("Creating a new product with name: {}", Dto.name());

        simulateSlowDbCall();

        ProductModel product = new ProductModel();

        product.setName(Dto.name());
        product.setDescription(Dto.description());
        product.setQuantity(Dto.quantity());
        product.setPrice(Dto.price());

        ProductModel saved = productRepository.save(product);

        return convertToDto(saved);
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts() {
        log.info("Fetching all products");

        simulateSlowDbCall();

        return productRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // READ BY ID
    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductResponseDto getProductById(Integer id) {

        log.info("Fetching product with ID: {} from database", id);

        simulateSlowDbCall();

        ProductModel product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));

        return convertToDto(product);
    }

    // UPDATE
    @CachePut(value = "products", key = "#id")
    public ProductResponseDto updateProduct(
            Integer id,
            ProductRequestDto Dto) {

        log.info("Updating product with ID: {}", id);
        simulateSlowDbCall();

        ProductModel product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));

        product.setName(Dto.name());
        product.setDescription(Dto.description());
        product.setQuantity(Dto.quantity());
        product.setPrice(Dto.price());

        ProductModel updated = productRepository.save(product);

        return convertToDto(updated);
    }

    // DELETE
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Integer id) {
        log.info("Deleting product with ID: {}", id);

        simulateSlowDbCall();

        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found with ID: " + id
            );
        }

        productRepository.deleteById(id);
    }

    // ENTITY TO Dto CONVERSION
    private ProductResponseDto convertToDto(ProductModel product) {

        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getQuantity(),
                product.getPrice()
        );
    }
}
