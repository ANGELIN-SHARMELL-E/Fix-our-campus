package com.example.fixourcampus.controller;

import com.example.fixourcampus.dto.ComplaintRequest;
import com.example.fixourcampus.entity.Complaint;
import com.example.fixourcampus.entity.ComplaintStatus;
import com.example.fixourcampus.service.ComplaintService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(
            ComplaintService complaintService) {

        this.complaintService = complaintService;
    }

    @PostMapping
    public Complaint createComplaint(
            @RequestBody ComplaintRequest request) {

        return complaintService.createComplaint(request);
    }

    @GetMapping
    public List<Complaint> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @GetMapping("/{id}")
    public Complaint getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<Complaint> getStudentComplaints(
            @PathVariable Long studentId) {

        return complaintService.getStudentComplaints(studentId);
    }

    @GetMapping("/department/{departmentId}")
    public List<Complaint> getDepartmentComplaints(
            @PathVariable Long departmentId) {

        return complaintService.getDepartmentComplaints(departmentId);
    }

    @PatchMapping("/{id}/status")
    public Complaint updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status) {

        return complaintService.updateStatus(id, status);
    }

    @PostMapping("/{id}/image")
    public Complaint uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return complaintService.uploadImage(id, file);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long id) {

        Resource resource = new FileSystemResource(
                complaintService.getImagePath(id));

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }

    @GetMapping("/department/{departmentId}/stats")
    public Map<String, Object> getDepartmentStats(
            @PathVariable Long departmentId) {

        return complaintService.getDepartmentStats(departmentId);
    }
}