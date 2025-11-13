package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class DepartmentDaoTest {

    @PersistenceContext
    private EntityManager entityManager;
    private DepartmentDao departmentDao;

    @BeforeEach
    void setUp() {
        departmentDao = new DepartmentDao();
        departmentDao.entityManager = entityManager;

        Department department = new Department("D001", "Computer Science", "1", new Date(), "University", "Engineering", "None", "1", "1", "1", "1");
        entityManager.persist(department);
    }

    @Test
    void findDepartmentByName_ShouldReturnEntity() {
        Optional<Department> found = departmentDao.findDepartmentByName("Computer Science");

        assertTrue(found.isPresent());
        assertEquals("D001", found.get().getId());
    }
}
