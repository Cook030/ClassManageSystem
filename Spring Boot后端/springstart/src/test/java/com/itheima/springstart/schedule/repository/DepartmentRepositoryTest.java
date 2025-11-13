package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department("D001", "Computer Science", "1", new Date(), "University", "Engineering", "None", "1", "1", "1", "1");
        departmentRepository.save(department);
    }

    @Test
    void save_ShouldPersistEntity() {
        Department newDept = new Department("D002", "Mathematics", "1", new Date(), "University", "Science", "None", "1", "1", "1", "1");
        Department saved = departmentRepository.save(newDept);

        assertNotNull(saved);
        assertEquals("Mathematics", saved.getName());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<Department> found = departmentRepository.findById("D001");

        assertTrue(found.isPresent());
        assertEquals("Computer Science", found.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<Department> allDepartments = departmentRepository.findAll();

        assertFalse(allDepartments.isEmpty());
        assertEquals(1, allDepartments.size());
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        departmentRepository.deleteById("D001");
        assertFalse(departmentRepository.existsById("D001"));
    }
}
