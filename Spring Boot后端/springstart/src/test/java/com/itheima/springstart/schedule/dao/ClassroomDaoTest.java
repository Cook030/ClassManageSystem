package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.Classroom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class ClassroomDaoTest {

    @PersistenceContext
    private EntityManager entityManager;

    private ClassroomDao classroomDao;

    @BeforeEach
    void setUp() {
        classroomDao = new ClassroomDao();
        classroomDao.entityManager = entityManager;

        Classroom classroom = new Classroom("R101", "A101", "Main", "Building A", 1, "Lecture Hall",
                50, "Y", "Y", "Admin Dept");
        entityManager.persist(classroom);
    }

    @Test
    void findClassroomByName_ShouldReturnEntity() {
        Optional<Classroom> found = classroomDao.findClassroomByName("A101");

        assertTrue(found.isPresent());
        assertEquals("R101", found.get().getId());
    }

    @Test
    void findClassroomsByBuilding_ShouldReturnList() {
        List<Classroom> classrooms = classroomDao.findClassroomsByBuilding("Building A");

        assertFalse(classrooms.isEmpty());
        assertEquals(1, classrooms.size());
    }
}
