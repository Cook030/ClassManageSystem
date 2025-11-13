package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Building;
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
class BuildingRepositoryTest {

    @Autowired
    private BuildingRepository buildingRepository;

    private Building building;

    @BeforeEach
    void setUp() {
        building = new Building("B101", "Science Building", "Main", "Y");
        buildingRepository.save(building);
    }

    @Test
    void save_ShouldPersistEntity() {
        Building newBuilding = new Building("B102", "Engineering Building", "Main", "Y");
        Building saved = buildingRepository.save(newBuilding);

        assertNotNull(saved);
        assertEquals("Engineering Building", saved.getName());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<Building> found = buildingRepository.findById("B101");

        assertTrue(found.isPresent());
        assertEquals("Science Building", found.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<Building> allBuildings = buildingRepository.findAll();

        assertFalse(allBuildings.isEmpty());
        assertEquals(1, allBuildings.size());
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        buildingRepository.deleteById("B101");
        assertFalse(buildingRepository.existsById("B101"));
    }
}
