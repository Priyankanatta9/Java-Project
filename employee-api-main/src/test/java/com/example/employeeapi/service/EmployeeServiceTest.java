package com.example.employeeapi.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.employeeapi.dto.EmployeeDTO;
import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repo;

    @InjectMocks
    private EmployeeService service;

    private Employee employee; 
    private EmployeeDTO dto;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Jane");
        employee.setLastName("Doe");
        employee.setEmail("jane@example.com");
        employee.setDepartment("Engineering");
        employee.setSalary(new BigDecimal("75000.00"));

        dto = new EmployeeDTO();
        dto.setFirstName("Jane");
        dto.setLastName("Doe");
        dto.setEmail("jane@example.com");
        dto.setDepartment("Engineering");
        dto.setSalary(new BigDecimal("75000.00"));
    }

    // ── getAll ──────────────────────────────────────

    @Test
    void getAll_returnsAllEmployees() {
        when(repo.findAll()).thenReturn(Arrays.asList(employee));

        List<Employee> result = service.getAll();

        assertEquals(1, result.size());
        assertEquals("Jane", result.get(0).getFirstName());
        verify(repo, times(1)).findAll();
    }

    @Test
    void getAll_returnsEmptyList_whenNoEmployees() {
        when(repo.findAll()).thenReturn(List.of());

        List<Employee> result = service.getAll();

        assertTrue(result.isEmpty());
        verify(repo, times(1)).findAll();
    }

    // ── getById ─────────────────────────────────────

    @Test
    void getById_returnsEmployee_whenExists() {
        when(repo.findById(1L)).thenReturn(Optional.of(employee));

        Employee result = service.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("jane@example.com", result.getEmail());
    }

    @Test
    void getById_throwsException_whenNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> service.getById(99L));

        assertTrue(ex.getMessage().contains("99"));
    }

    // ── create ──────────────────────────────────────

    @Test
    void create_savesAndReturnsEmployee() {
        when(repo.save(any(Employee.class))).thenReturn(employee);

        Employee result = service.create(dto);

        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("jane@example.com", result.getEmail());
        verify(repo, times(1)).save(any(Employee.class));
    }

    @Test
    void create_mapsAllFieldsCorrectly() {
        when(repo.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        Employee result = service.create(dto);

        assertEquals(dto.getFirstName(), result.getFirstName());
        assertEquals(dto.getLastName(), result.getLastName());
        assertEquals(dto.getEmail(), result.getEmail());
        assertEquals(dto.getDepartment(), result.getDepartment());
        assertEquals(dto.getSalary(), result.getSalary());
    }

    // ── update ──────────────────────────────────────

    @Test
    void update_updatesAndReturnsEmployee() {
        EmployeeDTO updateDto = new EmployeeDTO();
        updateDto.setFirstName("Jane");
        updateDto.setLastName("Smith");
        updateDto.setEmail("jane.smith@example.com");
        updateDto.setDepartment("Product");
        updateDto.setSalary(new BigDecimal("90000.00"));

        when(repo.findById(1L)).thenReturn(Optional.of(employee));
        when(repo.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        Employee result = service.update(1L, updateDto);

        assertEquals("Smith", result.getLastName());
        assertEquals("Product", result.getDepartment());
        assertEquals(new BigDecimal("90000.00"), result.getSalary());
    }

    @Test
    void update_throwsException_whenEmployeeNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> service.update(99L, dto));

        verify(repo, never()).save(any());
    }

    // ── delete ──────────────────────────────────────

    @Test
    void delete_deletesEmployee_whenExists() {
        when(repo.existsById(1L)).thenReturn(true);
        doNothing().when(repo).deleteById(1L);

        assertDoesNotThrow(() -> service.delete(1L));

        verify(repo, times(1)).deleteById(1L);
    }

    @Test
    void delete_throwsException_whenNotFound() {
        when(repo.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class,
            () -> service.delete(99L));

        verify(repo, never()).deleteById(any());
    }
}