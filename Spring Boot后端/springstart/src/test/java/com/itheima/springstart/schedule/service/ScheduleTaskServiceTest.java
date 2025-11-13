package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.ScheduleTaskDao;
import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.repository.ScheduleTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleTaskServiceTest {

    @InjectMocks
    private ScheduleTaskService scheduleTaskService;

    @Mock
    private ScheduleTaskRepository scheduleTaskRepository;

    @Mock
    private ScheduleTaskDao scheduleTaskDao;

    private ScheduleTaskEntity scheduleTask;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        scheduleTask = new ScheduleTaskEntity("2023-2024-1", "C001", "操作系统", "T001", "李老师",
                "计算机1班", "CL001", 3.0, "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301");
    }

    @Test
    void testAddScheduleTask() {
        when(scheduleTaskRepository.save(scheduleTask)).thenReturn(scheduleTask);
        ScheduleTaskEntity savedTask = scheduleTaskService.addScheduleTask(scheduleTask);
        assertNotNull(savedTask);
        assertEquals("C001", savedTask.getCourseId());
    }

    @Test
    void testGetAllScheduleTasks() {
        when(scheduleTaskRepository.findAll()).thenReturn(List.of(scheduleTask));
        List<ScheduleTaskEntity> tasks = scheduleTaskService.getAllScheduleTasks();
        assertEquals(1, tasks.size());
    }

    @Test
    void testGetScheduleTaskById() {
        when(scheduleTaskRepository.findById("C001")).thenReturn(Optional.of(scheduleTask));
        Optional<ScheduleTaskEntity> foundTask = scheduleTaskService.getScheduleTaskById("C001");
        assertTrue(foundTask.isPresent());
        assertEquals("C001", foundTask.get().getCourseId());
    }

    @Test
    void testExistsById() {
        when(scheduleTaskRepository.existsById("C001")).thenReturn(true);
        assertTrue(scheduleTaskService.existsById("C001"));
    }

    @Test
    void testDeleteScheduleTask() {
        scheduleTaskService.deleteScheduleTask("C001");
        verify(scheduleTaskRepository, times(1)).deleteById("C001");
    }

    @Test
    void testGetTasksByCourseName() {
        when(scheduleTaskDao.findTasksByCourseName("操作系统")).thenReturn(List.of(scheduleTask));
        List<ScheduleTaskEntity> tasks = scheduleTaskService.getTasksByCourseName("操作系统");
        assertEquals(1, tasks.size());
        assertEquals("操作系统", tasks.get(0).getCourseName());
    }
}
