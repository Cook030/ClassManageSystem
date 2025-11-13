package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import jakarta.persistence.PersistenceContext;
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
class MajorDataDaoTest {

    @PersistenceContext
    private EntityManager entityManager;

    private MajorDataDao majorDataDao;

    @BeforeEach
    void setUp() {
        majorDataDao = new MajorDataDao();
        majorDataDao.entityManager = entityManager;

        MajorDataEntity major = new MajorDataEntity("CS01", "Computer Science", "CS", 4, "Active", "Engineering", "Undergraduate");
        entityManager.persist(major);
    }

    @Test
    void findMajorByName_ShouldReturnEntity() {
        Optional<MajorDataEntity> foundMajor = majorDataDao.findMajorByName("Computer Science");

        assertTrue(foundMajor.isPresent());
        assertEquals("CS01", foundMajor.get().getMajorId());
    }

    @Test
    void findMajorsByDepartment_ShouldReturnList() {
        List<MajorDataEntity> majors = majorDataDao.findMajorsByDepartment("Engineering");

        assertFalse(majors.isEmpty());
        assertEquals(1, majors.size());
    }
}
