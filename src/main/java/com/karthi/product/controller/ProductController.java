
package com.karthi.product.controller;

import com.karthi.product.dto.ProductRequestDto;
import com.karthi.product.dto.ProductResponseDto;
import com.karthi.product.service.ProductService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(
            @RequestBody ProductRequestDto Dto) {

        ProductResponseDto response =
                productService.createProduct(Dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Create With List
    @PostMapping("/list")
    public String createListOfProduct(
            @RequestBody List<ProductRequestDto> Dtos) {


        for(ProductRequestDto d: Dtos){
            productService.createProduct(d);
        }

        return "Products created successfully!";
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {

        return ResponseEntity.ok(
                productService.getAllProducts()
        );
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(
            @PathVariable Integer id,
            @RequestBody ProductRequestDto Dto) {

        return ResponseEntity.ok(
                productService.updateProduct(id, Dto)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Integer id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}
