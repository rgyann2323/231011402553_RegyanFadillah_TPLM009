package com.unpam.pos.controller;

import com.unpam.pos.model.Category;
import com.unpam.pos.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService service;

    // 🔹 GET semua data
    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }

    // 🔹 GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 POST (tambah data)
    @PostMapping
    public Category create(@RequestBody Category category) {
        return service.save(category);
    }

    // 🔹 PUT (update data)
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @RequestBody Category details) {
        return service.getById(id)
                .map(category -> {
                    category.setName(details.getName());
                    category.setDescription(details.getDescription());
                    return ResponseEntity.ok(service.save(category));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 DELETE (hapus data)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.getById(id)
                .map(category -> {
                    service.delete(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().<Void>build());
    }
}