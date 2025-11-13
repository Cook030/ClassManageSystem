package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.ClassEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class ClassDaoTest {

    @PersistenceContext
    private EntityManager entityManager;

    private ClassDao classDao;

    @BeforeEach
    void setUp() {
        classDao = new ClassDao();
        classDao.entityManager = entityManager;

        // 预插入一条班级数据
        ClassEntity classEntity = new ClassEntity("C101", "Software Engineering", 4, "UG", "Regular",
                2026, "N", 60, 80, 2022, "Engineering", "CS01", "Computer Science", "Main", "A1-101");

        entityManager.persist(classEntity);
        entityManager.flush();
    }

    /**
     * 测试通过班级名称查询
     */
    @Test
    void findClassByName_ShouldReturnEntity() {
        Optional<ClassEntity> found = classDao.findClassByName("Software Engineering");

        assertTrue(found.isPresent(), "应该找到班级");
        assertEquals("C101", found.get().getId());
    }

    /**
     * 测试通过专业名称查询
     */
    @Test
    void findClassesByProfessionalName_ShouldReturnList() {
        List<ClassEntity> classes = classDao.findClassesByProfessionalName("Computer Science");

        assertFalse(classes.isEmpty(), "结果不应该为空");
        assertEquals(1, classes.size());
    }

    /**
     * 测试通过院系查询
     */
    @Test
    void findClassesByAffiliation_ShouldReturnList() {
        List<ClassEntity> classes = classDao.findClassesByAffiliation("Engineering");

        assertFalse(classes.isEmpty(), "结果不应该为空");
        assertEquals(1, classes.size());
    }

    /**
     * 测试查询一个不存在的班级
     */
    @Test
    void findClassByName_ShouldReturnEmpty() {
        Optional<ClassEntity> found = classDao.findClassByName("Unknown");

        assertFalse(found.isPresent(), "不应该找到班级");
    }
}
