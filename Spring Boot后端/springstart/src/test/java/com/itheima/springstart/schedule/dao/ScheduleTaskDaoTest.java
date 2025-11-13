package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ScheduleTaskDaoTest {

    @InjectMocks
    private ScheduleTaskDao scheduleTaskDao;

    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<ScheduleTaskEntity> query;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindTasksByCourseName() {
        ScheduleTaskEntity scheduleTask = new ScheduleTaskEntity("2023-2024-1", "C001", "操作系统", "T001", "李老师",
                "计算机1班", "CL001", 3.0, "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301");

        when(entityManager.createQuery(anyString(), eq(ScheduleTaskEntity.class))).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(scheduleTask));

        List<ScheduleTaskEntity> tasks = scheduleTaskDao.findTasksByCourseName("操作系统");
        assertEquals(1, tasks.size());
        assertEquals("操作系统", tasks.get(0).getCourseName());
    }
}
