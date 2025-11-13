package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.BuildingDao;
import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.repository.BuildingRepository;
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
class BuildingServiceTest {

    @Mock
    private BuildingRepository buildingRepository;

    @Mock
    private BuildingDao buildingDao;

    @InjectMocks
    private BuildingService buildingService;

    @Test
    void addBuilding_ShouldSaveEntity() {
        Building building = new Building("B101", "Science Building", "Main", "Y");
        when(buildingRepository.save(building)).thenReturn(building);

        Building saved = buildingService.addBuilding(building);
        assertNotNull(saved);
        assertEquals("Science Building", saved.getName());
    }

    @Test
    void getBuildingByName_ShouldReturnEntity() {
        when(buildingDao.findBuildingByName("Science Building")).thenReturn(Optional.of(new Building("B101", "Science Building", "Main", "Y")));

        Optional<Building> found = buildingService.getBuildingByName("Science Building");
        assertTrue(found.isPresent());
        assertEquals("B101", found.get().getId());
    }
}
