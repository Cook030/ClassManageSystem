package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.MajorDataDao;
import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.repository.MajorDataRepository;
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
class MajorDataServiceTest {

    @Mock
    private MajorDataRepository majorDataRepository;

    @Mock
    private MajorDataDao majorDataDao;

    @InjectMocks
    private MajorDataService majorDataService;

    @Test
    void addMajor_ShouldSaveEntity() {
        MajorDataEntity major = new MajorDataEntity("CS01", "Computer Science", "CS", 4, "Active", "Engineering", "Undergraduate");
        when(majorDataRepository.save(major)).thenReturn(major);

        MajorDataEntity savedMajor = majorDataService.addMajor(major);
        assertNotNull(savedMajor);
        assertEquals("Computer Science", savedMajor.getName());
    }

    @Test
    void getAllMajors_ShouldReturnList() {
        when(majorDataRepository.findAll()).thenReturn(List.of(new MajorDataEntity()));

        List<MajorDataEntity> majors = majorDataService.getAllMajors();
        assertEquals(1, majors.size());
    }

    @Test
    void getMajorByName_ShouldReturnEntity() {
        when(majorDataDao.findMajorByName("Computer Science")).thenReturn(Optional.of(new MajorDataEntity("CS01", "Computer Science", "CS", 4, "Active", "Engineering", "Undergraduate")));

        Optional<MajorDataEntity> foundMajor = majorDataService.getMajorByName("Computer Science");
        assertTrue(foundMajor.isPresent());
        assertEquals("CS01", foundMajor.get().getMajorId());
    }
}
