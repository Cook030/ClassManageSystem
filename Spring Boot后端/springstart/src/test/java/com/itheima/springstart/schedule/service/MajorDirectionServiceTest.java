package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.repository.MajorDirectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MajorDirectionServiceTest {

    @Mock
    private MajorDirectionRepository majorDirectionRepository;

    @InjectMocks
    private MajorDirectionService majorDirectionService;

    private MajorDirectionEntity majorDirection;

    @BeforeEach
    void setUp() {
        majorDirection = new MajorDirectionEntity("1", "Software Engineering", "2024", "Computer Science", "CS01", "Computer Science Major");
    }

    @Test
    void addMajorDirection_ShouldReturnSavedEntity() {
        when(majorDirectionRepository.save(any(MajorDirectionEntity.class))).thenReturn(majorDirection);
        MajorDirectionEntity savedEntity = majorDirectionService.addMajorDirection(majorDirection);
        assertNotNull(savedEntity);
        assertEquals("Software Engineering", savedEntity.getName());
    }

    @Test
    void getAllMajorDirections_ShouldReturnList() {
        List<MajorDirectionEntity> list = Arrays.asList(majorDirection);
        when(majorDirectionRepository.findAll()).thenReturn(list);

        List<MajorDirectionEntity> result = majorDirectionService.getAllMajorDirections();
        assertEquals(1, result.size());
    }

    @Test
    void getMajorDirectionById_ShouldReturnEntity() {
        when(majorDirectionRepository.findById("1")).thenReturn(Optional.of(majorDirection));
        Optional<MajorDirectionEntity> result = majorDirectionService.getMajorDirectionById("1");
        assertTrue(result.isPresent());
        assertEquals("Software Engineering", result.get().getName());
    }

    @Test
    void existsById_ShouldReturnTrue() {
        when(majorDirectionRepository.existsById("1")).thenReturn(true);
        assertTrue(majorDirectionService.existsById("1"));
    }

    @Test
    void getMajorDirectionCount_ShouldReturnCorrectCount() {
        when(majorDirectionRepository.count()).thenReturn(1L);
        assertEquals(1, majorDirectionService.getMajorDirectionCount());
    }

    @Test
    void updateMajorDirection_ShouldReturnUpdatedEntity() {
        when(majorDirectionRepository.save(any(MajorDirectionEntity.class))).thenReturn(majorDirection);
        MajorDirectionEntity updatedEntity = majorDirectionService.updateMajorDirection(majorDirection);
        assertEquals("Software Engineering", updatedEntity.getName());
    }

    @Test
    void deleteMajorDirection_ShouldInvokeRepositoryDelete() {
        doNothing().when(majorDirectionRepository).deleteById("1");
        majorDirectionService.deleteMajorDirection("1");
        verify(majorDirectionRepository, times(1)).deleteById("1");
    }

    @Test
    void deleteAllMajorDirections_ShouldInvokeRepositoryDeleteAll() {
        doNothing().when(majorDirectionRepository).deleteAll();
        majorDirectionService.deleteAllMajorDirections();
        verify(majorDirectionRepository, times(1)).deleteAll();
    }
}
