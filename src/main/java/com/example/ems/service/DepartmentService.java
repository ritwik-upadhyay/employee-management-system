package com.example.ems.service;

import com.example.ems.dto.DepartmentRequest;
import com.example.ems.exception.BusinessException;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.model.Department;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with id " + id + " was not found."));
    }

    public Department createDepartment(DepartmentRequest request) {
        departmentRepository.findByName(request.getName())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("A department with the same name already exists.");
                });

        Department department = new Department();
        department.setName(request.getName().trim());
        department.setLocation(request.getLocation().trim());
        return departmentRepository.save(department);
    }

    public Department updateDepartment(Long id, DepartmentRequest request) {
        Department existing = getDepartmentById(id);
        departmentRepository.findByName(request.getName())
                .filter(department -> !department.getId().equals(id))
                .ifPresent(department -> {
                    throw new DuplicateResourceException("A department with the same name already exists.");
                });

        existing.setName(request.getName().trim());
        existing.setLocation(request.getLocation().trim());
        return departmentRepository.update(existing);
    }

    public void deleteDepartment(Long id) {
        getDepartmentById(id);
        if (!employeeRepository.findByDepartmentId(id).isEmpty()) {
            throw new BusinessException("Cannot delete a department that still has employees assigned.");
        }
        departmentRepository.deleteById(id);
    }
}
