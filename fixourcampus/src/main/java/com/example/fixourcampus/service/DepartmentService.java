package com.example.fixourcampus.service;

import com.example.fixourcampus.entity.Department;
import com.example.fixourcampus.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository) {

        this.departmentRepository = departmentRepository;
    }

    public Department createDepartment(Department department) {

        Department newDepartment =
                new Department(department.getName());

        return departmentRepository.save(newDepartment);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow();
    }
}