package com.example.ems.repository;

import com.example.ems.model.Department;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository {

    List<Department> findAll();

    Optional<Department> findById(Long id);

    Optional<Department> findByName(String name);

    Department save(Department department);

    Department update(Department department);

    void deleteById(Long id);

    boolean existsById(Long id);
}
