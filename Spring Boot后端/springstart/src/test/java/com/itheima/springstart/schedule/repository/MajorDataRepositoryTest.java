package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.MajorDataEntity;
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
class MajorDataRepositoryTest {

    @Autowired
    private MajorDataRepository majorDataRepository;

    private MajorDataEntity majorData;

    @BeforeEach
    void setUp() {
        majorData = new MajorDataEntity("CS01", "Computer Science", "Computer Science", 4, "Active", "Engineering", "Undergraduate");
        majorDataRepository.save(majorData);
    }

    @Test
    void save_ShouldPersistEntity() {
        MajorDataEntity newMajor = new MajorDataEntity("AI01", "Artificial Intelligence", "AI", 4, "Pending", "Engineering", "Graduate");
        MajorDataEntity savedMajor = majorDataRepository.save(newMajor);

        assertNotNull(savedMajor);
        assertEquals("Artificial Intelligence", savedMajor.getName());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<MajorDataEntity> foundMajor = majorDataRepository.findById("CS01");

        assertTrue(foundMajor.isPresent());
        assertEquals("Computer Science", foundMajor.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<MajorDataEntity> allMajors = majorDataRepository.findAll();

        assertFalse(allMajors.isEmpty());
        assertEquals(1, allMajors.size());
    }

    @Test
    void existsById_ShouldReturnTrue() {
        assertTrue(majorDataRepository.existsById("CS01"));
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        majorDataRepository.deleteById("CS01");
        assertFalse(majorDataRepository.existsById("CS01"));
    }

    @Test
    void count_ShouldReturnCorrectCount() {
        assertEquals(1, majorDataRepository.count());
    }

    @Test
    void deleteAll_ShouldClearDatabase() {
        majorDataRepository.deleteAll();
        assertEquals(0, majorDataRepository.count());
    }
}
