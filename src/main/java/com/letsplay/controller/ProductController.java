package com.letsplay.controller;
import com.letsplay.dto.ProductDto;
import com.letsplay.entity.Product;
import com.letsplay.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    @Autowired
    public ProductController(ProductService productService) { this.productService = productService; }
    @GetMapping
    public ResponseEntity<List<Product>> getAll() { return ResponseEntity.ok(productService.getAllProducts()); }
    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductDto dto) { return ResponseEntity.ok(productService.createProduct(dto)); }
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable String id, @Valid @RequestBody ProductDto dto) { return ResponseEntity.ok(productService.updateProduct(id, dto)); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) { productService.deleteProduct(id); return ResponseEntity.noContent().build(); }
}
