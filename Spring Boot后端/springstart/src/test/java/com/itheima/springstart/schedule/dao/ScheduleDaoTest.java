package com.itheima.springstart.schedule.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Transactional
class ScheduleDaoTest {

    @Autowired
    private ScheduleDao scheduleDao;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        Schedule schedule = new Schedule("C001", "操作系统", "CL001", "T001", "周一", LocalDateTime.now(), "CR001");
        entityManager.persist(schedule);
        entityManager.flush();
    }

    @Test
    void testFindScheduleByCourseName() {
        List<Object[]> schedules = scheduleDao.findScheduleByCourseName("操作系统");
        assertFalse(schedules.isEmpty());
        assertEquals("操作系统", schedules.get(0)[0]);
    }
}
