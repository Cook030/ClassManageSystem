package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.ClassroomDao;
import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.repository.ClassroomRepository;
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
class ClassroomServiceTest {

    @Mock
    private ClassroomRepository classroomRepository;

    @Mock
    private ClassroomDao classroomDao;

    @InjectMocks
    private ClassroomService classroomService;

    @Test
    void addClassroom_ShouldSaveEntity() {
        Classroom classroom = new Classroom("R101", "A101", "Main", "Building A", 1, "Lecture Hall",
                50, "Y", "Y", "Admin Dept");
        when(classroomRepository.save(classroom)).thenReturn(classroom);

        Classroom saved = classroomService.addClassroom(classroom);
        assertNotNull(saved);
        assertEquals("A101", saved.getName());
    }

    @Test
    void getClassroomByName_ShouldReturnEntity() {
        when(classroomDao.findClassroomByName("A101")).thenReturn(Optional.of(new Classroom("R101", "A101", "Main", "Building A", 1, "Lecture Hall",
                50, "Y", "Y", "Admin Dept")));

        Optional<Classroom> found = classroomService.getClassroomByName("A101");
        assertTrue(found.isPresent());
        assertEquals("R101", found.get().getId());
    }
}
