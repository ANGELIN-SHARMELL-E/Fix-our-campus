package com.example.fixourcampus.repository;

import com.example.fixourcampus.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {
}