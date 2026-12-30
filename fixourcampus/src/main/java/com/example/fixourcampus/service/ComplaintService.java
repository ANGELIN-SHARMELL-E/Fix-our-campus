package com.example.fixourcampus.service;

import com.example.fixourcampus.dto.ComplaintRequest;
import com.example.fixourcampus.entity.*;
import com.example.fixourcampus.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    private final Path uploadDirectory = Path.of("uploads");

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create complaint

    public Complaint createComplaint(ComplaintRequest request) {

        User student = userRepository
                .findById(request.studentId())
                .orElseThrow();

        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only students can submit complaints"
            );
        }

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow();

        Complaint complaint = new Complaint();

        complaint.setTitle(request.title());
        complaint.setDescription(request.description());
        complaint.setLocation(request.location());
        complaint.setStudent(student);
        complaint.setCategory(category);

        // Automatic department assignment

        complaint.setDepartment(category.getDepartment());

        complaint.setStatus(ComplaintStatus.PENDING);
        complaint.setCreatedAt(LocalDateTime.now());

        return complaintRepository.save(complaint);
    }

    // Get all complaints

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Get complaint by ID

    public Complaint getComplaintById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow();
    }

    // Get complaints submitted by a student

    public List<Complaint> getStudentComplaints(Long studentId) {
        return complaintRepository.findByStudent_Id(studentId);
    }

    // Get complaints assigned to a department

    public List<Complaint> getDepartmentComplaints(Long departmentId) {
        return complaintRepository.findByDepartment_Id(departmentId);
    }

    // Update complaint status

    public Complaint updateStatus(
            Long id, ComplaintStatus status) {

        Complaint complaint = getComplaintById(id);

        ComplaintStatus currentStatus = complaint.getStatus();

        if (currentStatus == status) {
            return complaint;
        }

        if (currentStatus == ComplaintStatus.PENDING
                && status == ComplaintStatus.IN_PROGRESS) {

            complaint.setRespondedAt(LocalDateTime.now());

        } else if (currentStatus == ComplaintStatus.IN_PROGRESS
                && status == ComplaintStatus.RESOLVED) {

            complaint.setResolvedAt(LocalDateTime.now());

        } else {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status change"
            );
        }

        complaint.setStatus(status);

        return complaintRepository.save(complaint);
    }

    // Upload complaint image

    public Complaint uploadImage(
            Long id, MultipartFile file) throws IOException {

        Complaint complaint = getComplaintById(id);

        if (file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Image is required"
            );
        }

        BufferedImage image;

        try (var input = file.getInputStream()) {
            image = ImageIO.read(input);
        }

        if (image == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image"
            );
        }

        Files.createDirectories(uploadDirectory);

        String fileName = UUID.randomUUID() + ".png";

        Path filePath = uploadDirectory.resolve(fileName);

        ImageIO.write(image, "png", filePath.toFile());

        complaint.setImageName(fileName);

        return complaintRepository.save(complaint);
    }

    // Get complaint image path

    public Path getImagePath(Long id) {

        Complaint complaint = getComplaintById(id);

        if (complaint.getImageName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Image not found"
            );
        }

        Path path = uploadDirectory.resolve(
                complaint.getImageName());

        if (!Files.exists(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Image not found"
            );
        }

        return path;
    }

    // Department statistics

    public Map<String, Object> getDepartmentStats(
            Long departmentId) {

        List<Complaint> complaints =
                getDepartmentComplaints(departmentId);

        int pending = 0;
        int inProgress = 0;
        int resolved = 0;

        long totalResponseTime = 0;
        long totalResolutionTime = 0;

        int respondedCount = 0;
        int resolvedCount = 0;

        for (Complaint complaint : complaints) {

            switch (complaint.getStatus()) {

                case PENDING -> pending++;
                case IN_PROGRESS -> inProgress++;
                case RESOLVED -> resolved++;
            }

            if (complaint.getResponseTimeMinutes() != null) {

                totalResponseTime +=
                        complaint.getResponseTimeMinutes();

                respondedCount++;
            }

            if (complaint.getResolutionTimeMinutes() != null) {

                totalResolutionTime +=
                        complaint.getResolutionTimeMinutes();

                resolvedCount++;
            }
        }

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalComplaints", complaints.size());
        stats.put("pending", pending);
        stats.put("inProgress", inProgress);
        stats.put("resolved", resolved);

        stats.put("averageResponseTimeMinutes",
                respondedCount == 0 ? null :
                        (double) totalResponseTime / respondedCount);

        stats.put("averageResolutionTimeMinutes",
                resolvedCount == 0 ? null :
                        (double) totalResolutionTime / resolvedCount);

        return stats;
    }
}