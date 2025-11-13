package com.itheima.springstart.schedule.dao;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Holiday;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class HolidayDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 根据日期查找假期
    public Optional<Holiday> findHolidayByDate(Date date) {
        String jpql = "SELECT h FROM Holiday h WHERE h.date = :date";
        TypedQuery<Holiday> query = entityManager.createQuery(jpql, Holiday.class);
        query.setParameter("date", date);
        List<Holiday> result = query.getResultList();
        return result.stream().findFirst();
    }

    // 获取所有假期信息,按日期排序
    public List<Holiday> findAllHolidays() {
        String jpql = "SELECT h FROM Holiday h ORDER BY h.date";
        TypedQuery<Holiday> query = entityManager.createQuery(jpql, Holiday.class);
        return query.getResultList();
    }

    // 根据星期几查询假期
    public List<Holiday> findHolidaysByWeekdays(String weekdays) {
        String jpql = "SELECT h FROM Holiday h WHERE h.weekdays = :weekdays ORDER BY h.date";
        TypedQuery<Holiday> query = entityManager.createQuery(jpql, Holiday.class);
        query.setParameter("weekdays", weekdays);
        return query.getResultList();
    }

    // 根据课程日期查询假期
    public List<Holiday> findHolidaysByClassdays(String classdays) {
        String jpql = "SELECT h FROM Holiday h WHERE h.classdays = :classdays ORDER BY h.date";
        TypedQuery<Holiday> query = entityManager.createQuery(jpql, Holiday.class);
        query.setParameter("classdays", classdays);
        return query.getResultList();
    }

    // 查询指定日期范围内的假期
    public List<Holiday> findHolidaysBetweenDates(Date startDate, Date endDate) {
        String jpql = "SELECT h FROM Holiday h WHERE h.date BETWEEN :startDate AND :endDate ORDER BY h.date";
        TypedQuery<Holiday> query = entityManager.createQuery(jpql, Holiday.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
}