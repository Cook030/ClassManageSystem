package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.CourseDao;
import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseDao courseDao;

    @InjectMocks
    private CourseService courseService;

    @Test
    void addCourse_ShouldSaveEntity() {
        Course course = new Course("C001", "Software Engineering", "Core", "Compulsory", "Theory", "Mandatory",
                "CS Department", "Y", 64, 32, 16, 8, 8, 0, 4.0, 4, "N");
        when(courseRepository.save(course)).thenReturn(course);

        Course saved = courseService.addCourse(course);
        assertNotNull(saved);
        assertEquals("Software Engineering", saved.getName());
    }

    @Test
    void getCourseByName_ShouldReturnEntity() {
        when(courseDao.findCourseByName("Software Engineering")).thenReturn(Optional.of(new Course("C001", "Software Engineering", "Core", "Compulsory", "Theory", "Mandatory",
                "CS Department", "Y", 64, 32, 16, 8, 8, 0, 4.0, 4, "N")));

        Optional<Course> found = courseService.getCourseByName("Software Engineering");
        assertTrue(found.isPresent());
        assertEquals("C001", found.get().getId());
    }
}
