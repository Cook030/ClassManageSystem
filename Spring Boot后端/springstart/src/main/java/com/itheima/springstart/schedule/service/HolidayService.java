package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.HolidayDao;
import com.itheima.springstart.schedule.model.Holiday;
import com.itheima.springstart.schedule.repository.HolidayRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class HolidayService {

    private final HolidayDao holidayDao;
    private final HolidayRepository holidayRepository;

    @Autowired
    public HolidayService(HolidayDao holidayDao, HolidayRepository holidayRepository) {
        this.holidayDao = holidayDao;
        this.holidayRepository = holidayRepository;
    }

    @Transactional
    public Holiday addHoliday(Holiday holiday) {
        log.info("添加假期信息: {}", holiday);
        validateHoliday(holiday);
        if (holidayRepository.existsById(holiday.getId())) {
            log.error("假期ID已存在: {}", holiday.getId());
            throw new IllegalArgumentException("假期ID已存在: " + holiday.getId());
        }
        return holidayRepository.save(holiday);
    }

    @Transactional
    public Holiday updateHoliday(Holiday holiday) {
        log.info("更新假期信息: {}", holiday);
        validateHoliday(holiday);
        if (!holidayRepository.existsById(holiday.getId())) {
            log.error("假期记录不存在: {}", holiday.getId());
            throw new IllegalArgumentException("假期记录不存在: " + holiday.getId());
        }
        return holidayRepository.save(holiday);
    }

    @Transactional
    public void deleteHoliday(String id) {
        log.info("删除假期信息: {}", id);
        if (!holidayRepository.existsById(id)) {
            log.error("假期记录不存在: {}", id);
            throw new IllegalArgumentException("假期记录不存在: " + id);
        }
        holidayRepository.deleteById(id);
    }

    public Optional<Holiday> getHolidayById(String id) {
        log.info("查询假期信息: {}", id);
        return holidayRepository.findById(id);
    }

    public Optional<Holiday> getHolidayByDate(Date date) {
        log.info("根据日期查询假期: {}", date);
        return holidayDao.findHolidayByDate(date);
    }

    public List<Holiday> getAllHolidays() {
        log.info("获取所有假期信息");
        return holidayDao.findAllHolidays();
    }

    public List<Holiday> getHolidaysByWeekdays(String weekdays) {
        log.info("根据星期查询假期: {}", weekdays);
        return holidayDao.findHolidaysByWeekdays(weekdays);
    }

    public List<Holiday> getHolidaysByClassdays(String classdays) {
        log.info("根据课程日期查询假期: {}", classdays);
        return holidayDao.findHolidaysByClassdays(classdays);
    }

    public List<Holiday> getHolidaysBetweenDates(Date startDate, Date endDate) {
        log.info("查询日期范围内的假期: {} - {}", startDate, endDate);
        return holidayDao.findHolidaysBetweenDates(startDate, endDate);
    }

    private void validateHoliday(Holiday holiday) {
        if (holiday == null) {
            throw new IllegalArgumentException("假期信息不能为空");
        }
        if (holiday.getId() == null || holiday.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("假期ID不能为空");
        }
        if (holiday.getId().length() > 20) {
            throw new IllegalArgumentException("假期ID长度不能超过20个字符");
        }
        if (holiday.getWeekdays() != null && holiday.getWeekdays().length() > 255) {
            throw new IllegalArgumentException("星期几字段长度不能超过255个字符");
        }
        if (holiday.getClassdays() != null && holiday.getClassdays().length() > 255) {
            throw new IllegalArgumentException("课程日期字段长度不能超过255个字符");
        }
        if (holiday.getDate() == null) {
            throw new IllegalArgumentException("日期不能为空");
        }
    }
}