package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.ClassDao;
import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.repository.ClassRepository;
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
class ClassServiceTest {

    @Mock
    private ClassRepository classRepository;

    @Mock
    private ClassDao classDao;

    @InjectMocks
    private ClassService classService;

    @Test
    void addClass_ShouldSaveEntity() {
        ClassEntity classEntity = new ClassEntity("C101", "Software Engineering", 4, "UG", "Regular",
                2026, "N", 60, 80, 2022, "Engineering", "CS01", "Computer Science", "Main", "A1-101");
        when(classRepository.save(classEntity)).thenReturn(classEntity);

        ClassEntity saved = classService.addClass(classEntity);
        assertNotNull(saved);
        assertEquals("Software Engineering", saved.getName());
    }

    @Test
    void getClassByName_ShouldReturnEntity() {
        when(classDao.findClassByName("Software Engineering")).thenReturn(Optional.of(new ClassEntity("C101", "Software Engineering", 4, "UG", "Regular",
                2026, "N", 60, 80, 2022, "Engineering", "CS01", "Computer Science", "Main", "A1-101")));

        Optional<ClassEntity> found = classService.getClassByName("Software Engineering");
        assertTrue(found.isPresent());
        assertEquals("C101", found.get().getId());
    }
}
