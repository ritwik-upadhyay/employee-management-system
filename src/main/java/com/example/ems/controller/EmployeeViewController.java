package com.example.ems.controller;

import com.example.ems.dto.EmployeeRequest;
import com.example.ems.model.Employee;
import com.example.ems.service.DepartmentService;
import com.example.ems.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Controller
@RequestMapping("/employees")
public class EmployeeViewController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public EmployeeViewController(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String listEmployees(Model model) {
        List<Employee> employees = employeeService.getAllEmployees();
        model.addAttribute("employees", employees);
        model.addAttribute("employeeCount", employees.size());
        model.addAttribute("departmentCount", departmentService.getAllDepartments().size());
        model.addAttribute("averageSalary", calculateAverageSalary(employees));
        return "employees/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        prepareEmployeeForm(model, new EmployeeRequest(), "Add Employee", "/employees");
        return "employees/form";
    }

    @PostMapping
    public String createEmployee(@Valid @ModelAttribute("employeeRequest") EmployeeRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareEmployeeForm(model, request, "Add Employee", "/employees");
            return "employees/form";
        }

        employeeService.createEmployee(request);
        redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully.");
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        var employee = employeeService.getEmployeeById(id);
        EmployeeRequest request = new EmployeeRequest();
        request.setId(employee.getId());
        request.setFirstName(employee.getFirstName());
        request.setLastName(employee.getLastName());
        request.setEmail(employee.getEmail());
        request.setPhone(employee.getPhone());
        request.setJobTitle(employee.getJobTitle());
        request.setSalary(employee.getSalary());
        request.setHireDate(employee.getHireDate());
        request.setDepartmentId(employee.getDepartmentId());
        prepareEmployeeForm(model, request, "Edit Employee", "/employees/" + id);
        return "employees/form";
    }

    @PostMapping("/{id}")
    public String updateEmployee(@PathVariable Long id,
                                 @Valid @ModelAttribute("employeeRequest") EmployeeRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareEmployeeForm(model, request, "Edit Employee", "/employees/" + id);
            return "employees/form";
        }

        employeeService.updateEmployee(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        employeeService.deleteEmployee(id);
        redirectAttributes.addFlashAttribute("successMessage", "Employee deleted successfully.");
        return "redirect:/employees";
    }

    private void prepareEmployeeForm(Model model, EmployeeRequest request, String pageTitle, String formAction) {
        model.addAttribute("employeeRequest", request);
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("formSubtitle", "Capture employee profile, role, reporting department, and compensation details.");
    }

    private BigDecimal calculateAverageSalary(List<Employee> employees) {
        if (employees.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = employees.stream()
                .map(Employee::getSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(BigDecimal.valueOf(employees.size()), 2, RoundingMode.HALF_UP);
    }
}
