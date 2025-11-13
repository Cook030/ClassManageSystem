package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.DepartmentDao;
import com.itheima.springstart.schedule.model.Department;
import com.itheima.springstart.schedule.repository.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentDao departmentDao;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void addDepartment_ShouldSaveEntity() {
        Department department = new Department("D001", "Computer Science", "1", new Date(), "University", "Engineering", "None", "1", "1", "1", "1");
        when(departmentRepository.save(department)).thenReturn(department);

        Department saved = departmentService.addDepartment(department);
        assertNotNull(saved);
        assertEquals("Computer Science", saved.getName());
    }

    @Test
    void getDepartmentByName_ShouldReturnEntity() {
        when(departmentDao.findDepartmentByName("Computer Science")).thenReturn(Optional.of(new Department("D001", "Computer Science", "1", new Date(), "University", "Engineering", "None", "1", "1", "1", "1")));

        Optional<Department> found = departmentService.getDepartmentByName("Computer Science");
        assertTrue(found.isPresent());
        assertEquals("D001", found.get().getId());
    }
}
