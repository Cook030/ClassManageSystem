package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Classroom;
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
class ClassroomRepositoryTest {

    @Autowired
    private ClassroomRepository classroomRepository;

    private Classroom classroom;

    @BeforeEach
    void setUp() {
        classroom = new Classroom("R101", "A101", "Main", "Building A", 1, "Lecture Hall",
                50, "Y", "Y", "Admin Dept");
        classroomRepository.save(classroom);
    }

    @Test
    void save_ShouldPersistEntity() {
        Classroom newClassroom = new Classroom("R102", "B102", "Main", "Building B", 2, "Lab",
                30, "N", "Y", "Science Dept");
        Classroom saved = classroomRepository.save(newClassroom);

        assertNotNull(saved);
        assertEquals("B102", saved.getName());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<Classroom> found = classroomRepository.findById("R101");

        assertTrue(found.isPresent());
        assertEquals("A101", found.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<Classroom> allClassrooms = classroomRepository.findAll();

        assertFalse(allClassrooms.isEmpty());
        assertEquals(1, allClassrooms.size());
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        classroomRepository.deleteById("R101");
        assertFalse(classroomRepository.existsById("R101"));
    }
}
