package com.itheima.springstart.schedule.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void testSaveAndFindTeacher() {
        TeacherEntity teacher = new TeacherEntity();
        teacher.setId("T003");
        teacher.setName("王五");
        teacher.setGender("男");
        teacher.setEthnic("蒙古族");
        teacher.setUnit("物理学院");
        teacher.setExternal("N");

        // ✅ 保存
        teacherRepository.save(teacher);

        // ✅ 查询
        Optional<TeacherEntity> foundTeacher = teacherRepository.findById("T003");
        assertTrue(foundTeacher.isPresent());
        assertEquals("王五", foundTeacher.get().getName());
    }

    @Test
    void testDeleteTeacher() {
        TeacherEntity teacher = new TeacherEntity();
        teacher.setId("T004");
        teacher.setName("赵六");
        teacher.setGender("女");
        teacher.setEthnic("藏族");
        teacher.setUnit("化学学院");
        teacher.setExternal("Y");

        teacherRepository.save(teacher);

        // ✅ 删除
        teacherRepository.deleteById("T004");

        // ✅ 查询，应该不存在
        Optional<TeacherEntity> foundTeacher = teacherRepository.findById("T004");
        assertFalse(foundTeacher.isPresent());
    }
}
