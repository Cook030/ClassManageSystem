package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Course;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course("C001", "Software Engineering", "Core", "Compulsory", "Theory", "Mandatory",
                "CS Department", "Y", 64, 32, 16, 8, 8, 0, 4.0, 4, "N");
        courseRepository.save(course);
    }

    @Test
    void save_ShouldPersistEntity() {
        Course newCourse = new Course("C002", "Data Structures", "Core", "Compulsory", "Theory", "Mandatory",
                "CS Department", "Y", 80, 40, 20, 10, 10, 0, 5.0, 5, "N");
        Course saved = courseRepository.save(newCourse);

        assertNotNull(saved);
        assertEquals("Data Structures", saved.getName());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<Course> found = courseRepository.findById("C001");

        assertTrue(found.isPresent());
        assertEquals("Software Engineering", found.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<Course> allCourses = courseRepository.findAll();

        assertFalse(allCourses.isEmpty());
        assertEquals(1, allCourses.size());
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        courseRepository.deleteById("C001");
        assertFalse(courseRepository.existsById("C001"));
    }
}
