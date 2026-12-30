package com.example.fixourcampus.repository;

import com.example.fixourcampus.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {
}