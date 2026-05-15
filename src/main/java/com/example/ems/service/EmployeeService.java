package com.example.ems.service;

import com.example.ems.dto.EmployeeRequest;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.model.Employee;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with id " + id + " was not found."));
    }

    public Employee createEmployee(EmployeeRequest request) {
        validateUniqueEmail(request.getEmail(), null);
        ensureDepartmentExists(request.getDepartmentId());
        Employee employee = mapRequestToEmployee(request, new Employee());
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, EmployeeRequest request) {
        Employee existing = getEmployeeById(id);
        validateUniqueEmail(request.getEmail(), id);
        ensureDepartmentExists(request.getDepartmentId());
        Employee updatedEmployee = mapRequestToEmployee(request, existing);
        return employeeRepository.update(updatedEmployee);
    }

    public void deleteEmployee(Long id) {
        getEmployeeById(id);
        employeeRepository.deleteById(id);
    }

    private void validateUniqueEmail(String email, Long employeeId) {
        employeeRepository.findByEmail(email)
                .filter(employee -> employeeId == null || !employee.getId().equals(employeeId))
                .ifPresent(employee -> {
                    throw new DuplicateResourceException("An employee with the same email already exists.");
                });
    }

    private void ensureDepartmentExists(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department with id " + departmentId + " was not found.");
        }
    }

    private Employee mapRequestToEmployee(EmployeeRequest request, Employee employee) {
        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(request.getEmail().trim());
        employee.setPhone(request.getPhone().trim());
        employee.setJobTitle(request.getJobTitle().trim());
        employee.setSalary(request.getSalary());
        employee.setHireDate(request.getHireDate());
        employee.setDepartmentId(request.getDepartmentId());
        return employee;
    }
}
