package com.example.ems.repository;

import com.example.ems.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    List<Employee> findAll();

    Optional<Employee> findById(Long id);

    Optional<Employee> findByEmail(String email);

    List<Employee> findByDepartmentId(Long departmentId);

    Employee save(Employee employee);

    Employee update(Employee employee);

    void deleteById(Long id);

    boolean existsById(Long id);
}
