package com.example.employeeapi.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.employeeapi.dto.EmployeeDTO;
import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository repo;

    public List<Employee> getAll() {
        log.info("Fetching all employees");
        List<Employee> employees = repo.findAll();
        log.debug("Found {} employees", employees.size());
        return employees;
    }

    public Employee getById(Long id) {
        log.info("Fetching employee with id: {}", id);
        return repo.findById(id).orElseThrow(() -> {
            log.warn("Employee not found with id: {}", id);
            return new RuntimeException("Employee not found with id: " + id);
        });
    }

    public Employee create(EmployeeDTO dto) {
        log.info("Creating new employee with email: {}", dto.getEmail());
        Employee emp = new Employee();
        emp.setFirstName(dto.getFirstName());
        emp.setLastName(dto.getLastName());
        emp.setEmail(dto.getEmail());
        emp.setDepartment(dto.getDepartment());
        emp.setSalary(dto.getSalary());
        Employee saved = repo.save(emp);
        log.info("Successfully created employee with id: {}", saved.getId());
        return saved;
    }

    public Employee update(Long id, EmployeeDTO dto) {
        log.info("Updating employee with id: {}", id);
        Employee emp = getById(id);
        emp.setFirstName(dto.getFirstName());
        emp.setLastName(dto.getLastName());
        emp.setEmail(dto.getEmail());
        emp.setDepartment(dto.getDepartment());
        emp.setSalary(dto.getSalary());
        Employee updated = repo.save(emp);
        log.info("Successfully updated employee with id: {}", id);
        return updated;
    }

    public void delete(Long id) {
        log.info("Deleting employee with id: {}", id);
        if (!repo.existsById(id)) {
            log.warn("Attempted to delete non-existent employee with id: {}", id);
            throw new RuntimeException("Employee not found with id: " + id);
        }
        repo.deleteById(id);
        log.info("Successfully deleted employee with id: {}", id);
    }
}