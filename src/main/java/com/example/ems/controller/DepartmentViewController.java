package com.example.ems.controller;

import com.example.ems.dto.DepartmentRequest;
import com.example.ems.model.Department;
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

import java.util.List;

@Controller
@RequestMapping("/departments")
public class DepartmentViewController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentViewController(DepartmentService departmentService, EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
    }

    @GetMapping
    public String listDepartments(Model model) {
        List<Department> departments = departmentService.getAllDepartments();
        model.addAttribute("departments", departments);
        model.addAttribute("departmentCount", departments.size());
        model.addAttribute("employeeCount", employeeService.getAllEmployees().size());
        return "departments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("departmentRequest", new DepartmentRequest());
        model.addAttribute("pageTitle", "Add Department");
        model.addAttribute("formAction", "/departments");
        model.addAttribute("formSubtitle", "Maintain the official department structure and office assignment metadata.");
        return "departments/form";
    }

    @PostMapping
    public String createDepartment(@Valid @ModelAttribute("departmentRequest") DepartmentRequest request,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add Department");
            model.addAttribute("formAction", "/departments");
            model.addAttribute("formSubtitle", "Maintain the official department structure and office assignment metadata.");
            return "departments/form";
        }

        departmentService.createDepartment(request);
        redirectAttributes.addFlashAttribute("successMessage", "Department created successfully.");
        return "redirect:/departments";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        var department = departmentService.getDepartmentById(id);
        DepartmentRequest request = new DepartmentRequest();
        request.setId(department.getId());
        request.setName(department.getName());
        request.setLocation(department.getLocation());

        model.addAttribute("departmentRequest", request);
        model.addAttribute("pageTitle", "Edit Department");
        model.addAttribute("formAction", "/departments/" + id);
        model.addAttribute("formSubtitle", "Update department identity and location details without affecting employee records.");
        return "departments/form";
    }

    @PostMapping("/{id}")
    public String updateDepartment(@PathVariable Long id,
                                   @Valid @ModelAttribute("departmentRequest") DepartmentRequest request,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Department");
            model.addAttribute("formAction", "/departments/" + id);
            model.addAttribute("formSubtitle", "Update department identity and location details without affecting employee records.");
            return "departments/form";
        }

        departmentService.updateDepartment(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Department updated successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/{id}/delete")
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        departmentService.deleteDepartment(id);
        redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully.");
        return "redirect:/departments";
    }
}
