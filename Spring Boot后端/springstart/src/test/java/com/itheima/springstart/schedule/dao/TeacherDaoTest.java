package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.repository.TeacherRepository;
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
class TeacherDaoTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private TeacherDao teacherDao;

    @Test
    void testFindTeacherByName() {
        TeacherEntity teacher = new TeacherEntity();
        teacher.setId("T005");
        teacher.setName("周七");
        teacher.setGender("男");
        teacher.setEthnic("维吾尔族");
        teacher.setUnit("电子学院");
        teacher.setExternal("N");

        teacherRepository.save(teacher);

        Optional<TeacherEntity> foundTeacher = teacherDao.findTeacherByName("周七");
        assertTrue(foundTeacher.isPresent());
        assertEquals("周七", foundTeacher.get().getName());
    }

    @Test
    void testFindTeachersByUnit() {
        TeacherEntity teacher1 = new TeacherEntity();
        teacher1.setId("T006");
        teacher1.setName("吴八");
        teacher1.setUnit("生物学院");

        TeacherEntity teacher2 = new TeacherEntity();
        teacher2.setId("T007");
        teacher2.setName("郑九");
        teacher2.setUnit("生物学院");

        teacherRepository.save(teacher1);
        teacherRepository.save(teacher2);

        List<TeacherEntity> teachers = teacherDao.findTeachersByUnit("生物学院");
        assertEquals(2, teachers.size());
    }
}
