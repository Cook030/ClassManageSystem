package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.ClassEntity;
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
class ClassRepositoryTest {

    @Autowired
    private ClassRepository classRepository;

    private ClassEntity classEntity;

    @BeforeEach
    void setUp() {
        // 预插入一条班级数据
        classEntity = new ClassEntity("C101", "Software Engineering", 4, "UG", "Regular",
                2026, "N", 60, 80, 2022, "Engineering", "CS01", "Computer Science", "Main", "A1-101");

        classRepository.save(classEntity);
    }

    /**
     * 测试保存班级
     */
    @Test
    void save_ShouldPersistEntity() {
        ClassEntity newClass = new ClassEntity("C102", "Data Science", 4, "UG", "Regular",
                2026, "N", 50, 70, 2022, "Engineering", "CS02", "Data Science", "Main", "A1-102");

        ClassEntity saved = classRepository.save(newClass);

        assertNotNull(saved);
        assertEquals("Data Science", saved.getName());
    }

    /**
     * 测试通过 ID 查询班级
     */
    @Test
    void findById_ShouldReturnEntity() {
        Optional<ClassEntity> found = classRepository.findById("C101");

        assertTrue(found.isPresent(), "应该找到班级");
        assertEquals("Software Engineering", found.get().getName());
    }

    /**
     * 测试查询所有班级
     */
    @Test
    void findAll_ShouldReturnAllEntities() {
        List<ClassEntity> allClasses = classRepository.findAll();

        assertFalse(allClasses.isEmpty(), "班级列表不应该为空");
        assertEquals(1, allClasses.size());
    }

    /**
     * 测试删除班级
     */
    @Test
    void deleteById_ShouldRemoveEntity() {
        classRepository.deleteById("C101");
        assertFalse(classRepository.existsById("C101"), "删除后班级不应该存在");
    }

    /**
     * 测试查询不存在的班级
     */
    @Test
    void findById_ShouldReturnEmpty() {
        Optional<ClassEntity> found = classRepository.findById("C999");

        assertFalse(found.isPresent(), "不应该找到班级");
    }
}
