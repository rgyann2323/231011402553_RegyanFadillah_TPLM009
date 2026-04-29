package com.unpam.pos.controller;

import com.unpam.pos.model.Product;
import com.unpam.pos.service.POSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private POSService posService;

    @GetMapping
    public List<Product> getAllProducts() {
        return posService.getAllProducts();
    }

    @GetMapping("/page")
    public Page<Product> getAllProductsPaginated(Pageable pageable) {
        return posService.getAllProducts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return posService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return posService.saveProduct(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        return posService.getProductById(id)
                .map(product -> {
                    product.setName(productDetails.getName());
                    product.setPrice(productDetails.getPrice());
                    return ResponseEntity.ok(posService.saveProduct(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        return posService.getProductById(id)
                .map(product -> {
                    posService.deleteProduct(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String name) {
        return posService.searchProducts(name);
    }

    @GetMapping("/search/page")
    public Page<Product> searchProductsPaginated(@RequestParam String name, Pageable pageable) {
        return posService.searchProducts(name, pageable);
    }

    @GetMapping("/expensive")
    public List<Product> getExpensiveProducts(@RequestParam double minPrice) {
        return posService.getProductsExpensiveThan(minPrice);
    }
}
