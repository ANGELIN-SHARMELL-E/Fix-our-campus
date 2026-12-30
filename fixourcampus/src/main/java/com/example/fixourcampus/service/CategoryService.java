package com.example.fixourcampus.service;

import com.example.fixourcampus.dto.CategoryRequest;
import com.example.fixourcampus.entity.Category;
import com.example.fixourcampus.entity.Department;
import com.example.fixourcampus.repository.CategoryRepository;
import com.example.fixourcampus.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            DepartmentRepository departmentRepository) {

        this.categoryRepository = categoryRepository;
        this.departmentRepository = departmentRepository;
    }

    public Category createCategory(CategoryRequest request) {

        Department department = departmentRepository
                .findById(request.departmentId())
                .orElseThrow();

        Category category = new Category();

        category.setName(request.name());
        category.setDepartment(department);

        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow();
    }
}