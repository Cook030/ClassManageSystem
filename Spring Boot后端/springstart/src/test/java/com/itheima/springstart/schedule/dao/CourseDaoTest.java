package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.Course;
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
class CourseDaoTest {

    @PersistenceContext
    private EntityManager entityManager;

    private CourseDao courseDao;

    @BeforeEach
    void setUp() {
        courseDao = new CourseDao();
        courseDao.entityManager = entityManager;

        Course course = new Course("C001", "Software Engineering", "Core", "Compulsory", "Theory", "Mandatory",
                "CS Department", "Y", 64, 32, 16, 8, 8, 0, 4.0, 4, "N");
        entityManager.persist(course);
    }

    @Test
    void findCourseByName_ShouldReturnEntity() {
        Optional<Course> found = courseDao.findCourseByName("Software Engineering");

        assertTrue(found.isPresent());
        assertEquals("C001", found.get().getId());
    }

    @Test
    void findCoursesByDepartment_ShouldReturnList() {
        List<Course> courses = courseDao.findCoursesByDepartment("CS Department");

        assertFalse(courses.isEmpty());
        assertEquals(1, courses.size());
    }
}
