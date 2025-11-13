package com.itheima.springstart.schedule.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class ScheduleRepositoryTest {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Test
    void testSaveAndFindById() {
        Schedule schedule = new Schedule("C001", "操作系统", "CL001", "T001", "周一", LocalDateTime.now(), "CR001");
        scheduleRepository.save(schedule);

        Optional<Schedule> foundSchedule = scheduleRepository.findById("C001");
        assertTrue(foundSchedule.isPresent());
        assertEquals("操作系统", foundSchedule.get().getCourseName());
    }

    @Test
    void testDelete() {
        Schedule schedule = new Schedule("C002", "计算机网络", "CL002", "T002", "周二", LocalDateTime.now(), "CR002");
        scheduleRepository.save(schedule);

        scheduleRepository.deleteById("C002");

        Optional<Schedule> foundSchedule = scheduleRepository.findById("C002");
        assertFalse(foundSchedule.isPresent());
    }
}
