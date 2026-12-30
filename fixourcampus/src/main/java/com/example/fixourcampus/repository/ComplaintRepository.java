package com.example.fixourcampus.repository;

import com.example.fixourcampus.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudent_Id(Long studentId);

    List<Complaint> findByDepartment_Id(Long departmentId);
}