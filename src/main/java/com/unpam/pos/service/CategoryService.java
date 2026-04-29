package com.unpam.pos.service;

import com.unpam.pos.model.Category;
import com.unpam.pos.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository repo;

    // 🔹 Ambil semua data
    public List<Category> getAll() {
        return repo.findAll();
    }

    // 🔹 Ambil berdasarkan ID
    public Optional<Category> getById(Long id) {
        return repo.findById(id);
    }

    // 🔹 Simpan data (POST & PUT)
    public Category save(Category category) {
        return repo.save(category);
    }

    // 🔹 Hapus data
    public void delete(Long id) {
        repo.deleteById(id);
    }

    // 🔹 Search (optional, kalau dipakai)
    public List<Category> search(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }
}