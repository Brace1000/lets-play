package com.letsplay.service;
import com.letsplay.dto.ProductDto;
import com.letsplay.entity.Product;
import com.letsplay.entity.User;
import com.letsplay.repository.ProductRepository;
import com.letsplay.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    @Autowired
    public ProductService(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    public List<Product> getAllProducts() { return productRepository.findAll(); }
    public Product createProduct(ProductDto dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setUserId(user.getId());
        return productRepository.save(product);
    }
    @PreAuthorize("@productService.isOwner(#id) or hasRole('ADMIN')")
    public Product updateProduct(String id, ProductDto dto) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        return productRepository.save(product);
    }
    @PreAuthorize("@productService.isOwner(#id) or hasRole('ADMIN')")
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) throw new RuntimeException("Product not found");
        productRepository.deleteById(id);
    }
    public boolean isOwner(String productId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);
        return user != null && product != null && product.getUserId().equals(user.getId());
    }
}
