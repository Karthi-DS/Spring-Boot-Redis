
package com.karthi.product.service;

import com.karthi.product.dto.ProductRequestDto;
import com.karthi.product.dto.ProductResponseDto;
import com.karthi.product.model.ProductModel;
import com.karthi.product.dao.ProductDao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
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

        simulateSlowDbCall();

        return productRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // READ BY ID
    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(Integer id) {

        simulateSlowDbCall();

        ProductModel product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id
                ));

        return convertToDto(product);
    }

    // UPDATE
    public ProductResponseDto updateProduct(
            Integer id,
            ProductRequestDto Dto) {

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
    public void deleteProduct(Integer id) {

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
