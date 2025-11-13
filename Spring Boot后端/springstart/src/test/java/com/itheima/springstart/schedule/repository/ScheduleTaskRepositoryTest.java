package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class ScheduleTaskRepositoryTest {

    @Autowired
    private ScheduleTaskRepository scheduleTaskRepository;

    @Test
    void testSaveScheduleTask() {
        ScheduleTaskEntity task = new ScheduleTaskEntity();
        task.setCourseId("C001");
        ScheduleTaskEntity savedTask = scheduleTaskRepository.save(task);
        assertNotNull(savedTask);
    }
}
