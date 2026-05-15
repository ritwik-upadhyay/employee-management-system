package com.example.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DepartmentRequest {

    private Long id;

    @NotBlank(message = "Department name is required.")
    @Size(max = 100, message = "Department name must be at most 100 characters.")
    private String name;

    @NotBlank(message = "Location is required.")
    @Size(max = 100, message = "Location must be at most 100 characters.")
    private String location;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
