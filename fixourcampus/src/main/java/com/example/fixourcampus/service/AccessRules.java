package com.example.fixourcampus.service;

import com.example.fixourcampus.entity.User;
import com.example.fixourcampus.entity.Complaint;

import com.example.fixourcampus.repository.UserRepository;
import com.example.fixourcampus.repository.ComplaintRepository;

import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Objects;

@Component("access")
public class AccessRules {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;

    public AccessRules(
            UserRepository userRepository,
            ComplaintRepository complaintRepository
    ) {

        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
    }

    private User currentUser() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return null;
        }

        try {

            Long id = Long.valueOf(authentication.getName());

            return userRepository.findById(id).orElse(null);

        } catch (NumberFormatException e) {

            return null;
        }
    }

    private boolean hasRole(User user, String role) {

        return user != null
                && user.getRole() != null
                && user.getRole().name().equals(role);
    }

    public boolean student(Long studentId) {

        User user = currentUser();

        return hasRole(user, "STUDENT")
                && Objects.equals(user.getId(), studentId);
    }

    public boolean studentList(Long studentId) {

        return hasRole(currentUser(), "ADMIN")
                || student(studentId);
    }

    public boolean department(Long departmentId) {

        User user = currentUser();

        if (hasRole(user, "ADMIN")) {
            return true;
        }

        return hasRole(user, "STAFF")
                && user.getDepartment() != null
                && Objects.equals(
                user.getDepartment().getId(),
                departmentId
        );
    }

    private boolean ownsComplaint(User user, Complaint complaint) {

        return hasRole(user, "STUDENT")
                && complaint.getStudent() != null
                && Objects.equals(
                user.getId(),
                complaint.getStudent().getId()
        );
    }

    private boolean assignedDepartment(
            User user,
            Complaint complaint
    ) {

        return hasRole(user, "STAFF")
                && user.getDepartment() != null
                && complaint.getDepartment() != null
                && Objects.equals(
                user.getDepartment().getId(),
                complaint.getDepartment().getId()
        );
    }

    public boolean readComplaint(Long id) {

        User user = currentUser();

        return complaintRepository.findById(id)
                .map(complaint ->
                        hasRole(user, "ADMIN")
                                || ownsComplaint(user, complaint)
                                || assignedDepartment(user, complaint)
                )
                .orElse(false);
    }

    public boolean upload(Long id) {

        User user = currentUser();

        return complaintRepository.findById(id)
                .map(complaint -> ownsComplaint(user, complaint))
                .orElse(false);
    }

    public boolean updateStatus(Long id) {

        User user = currentUser();

        return complaintRepository.findById(id)
                .map(complaint ->
                        assignedDepartment(user, complaint)
                )
                .orElse(false);
    }
}