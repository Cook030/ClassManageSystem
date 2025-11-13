package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class MajorDirectionRepositoryTest {

    @Autowired
    private MajorDirectionRepository majorDirectionRepository;

    private MajorDirectionEntity majorDirection;

    @BeforeEach
    void setUp() {
        majorDirection = new MajorDirectionEntity("1", "Software Engineering", "2024", "Computer Science", "CS01", "Computer Science Major");
        majorDirectionRepository.save(majorDirection); // 预先存入测试数据
    }

    @AfterEach
    void tearDown() {
        majorDirectionRepository.deleteAll(); // 清除所有数据，确保测试环境干净
    }

    @Test
    void save_ShouldPersistEntity() {
        MajorDirectionEntity newDirection = new MajorDirectionEntity("2", "Artificial Intelligence", "2025", "AI Department", "AI01", "Artificial Intelligence Major");
        MajorDirectionEntity saved = majorDirectionRepository.save(newDirection);

        assertNotNull(saved);
        assertEquals("Artificial Intelligence", saved.getName());
        assertEquals("2025", saved.getGrade());
    }

    @Test
    void findById_ShouldReturnEntity() {
        Optional<MajorDirectionEntity> found = majorDirectionRepository.findById("1");

        assertTrue(found.isPresent());
        assertEquals("Software Engineering", found.get().getName());
    }

    @Test
    void findAll_ShouldReturnAllEntities() {
        List<MajorDirectionEntity> allDirections = majorDirectionRepository.findAll();

        assertFalse(allDirections.isEmpty());
        assertEquals(1, allDirections.size());
    }

    @Test
    void existsById_ShouldReturnTrueIfEntityExists() {
        assertTrue(majorDirectionRepository.existsById("1"));
    }

    @Test
    void deleteById_ShouldRemoveEntity() {
        majorDirectionRepository.deleteById("1");

        Optional<MajorDirectionEntity> deleted = majorDirectionRepository.findById("1");
        assertFalse(deleted.isPresent());
    }

    @Test
    void count_ShouldReturnCorrectNumberOfRecords() {
        long count = majorDirectionRepository.count();
        assertEquals(1, count);

        majorDirectionRepository.save(new MajorDirectionEntity("2", "Cybersecurity", "2025", "Security Department", "SEC01", "Cybersecurity Major"));
        assertEquals(2, majorDirectionRepository.count());
    }

    @Test
    void deleteAll_ShouldClearDatabase() {
        majorDirectionRepository.deleteAll();
        assertEquals(0, majorDirectionRepository.count());
    }
}
