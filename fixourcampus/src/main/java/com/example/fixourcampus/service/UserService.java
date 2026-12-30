package com.example.fixourcampus.service;

import com.example.fixourcampus.dto.UserRequest;
import com.example.fixourcampus.entity.Department;
import com.example.fixourcampus.entity.Role;
import com.example.fixourcampus.entity.User;
import com.example.fixourcampus.repository.DepartmentRepository;
import com.example.fixourcampus.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public UserService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository) {

        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    public User createUser(UserRequest request) {

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());

        if (request.role() == Role.STAFF) {

            Department department = departmentRepository
                    .findById(request.departmentId())
                    .orElseThrow();

            user.setDepartment(department);
        }

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow();
    }
}