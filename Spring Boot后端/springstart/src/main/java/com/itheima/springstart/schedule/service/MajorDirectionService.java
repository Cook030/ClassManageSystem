package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.MajorDirectionDao;
import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.repository.MajorDirectionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class MajorDirectionService {

    private final MajorDirectionRepository majorDirectionRepository;
    private final MajorDirectionDao majorDirectionDao;

    @Autowired
    public MajorDirectionService(MajorDirectionRepository majorDirectionRepository, MajorDirectionDao majorDirectionDao) {
        this.majorDirectionRepository = majorDirectionRepository;
        this.majorDirectionDao = majorDirectionDao;
    }

    @Transactional
    public MajorDirectionEntity addMajorDirection(MajorDirectionEntity majorDirection) {
        log.info("添加专业方向: {}", majorDirection.getName());
        validateMajorDirection(majorDirection);
        if (majorDirectionRepository.existsById(majorDirection.getId())) {
            log.error("专业方向ID已存在: {}", majorDirection.getId());
            throw new IllegalArgumentException("专业方向ID已存在: " + majorDirection.getId());
        }
        Optional<MajorDirectionEntity> existingDirection = majorDirectionDao.findByName(majorDirection.getName());
        if (existingDirection.isPresent()) {
            log.error("专业方向名称已存在: {}", majorDirection.getName());
            throw new IllegalArgumentException("专业方向名称已存在: " + majorDirection.getName());
        }
        return majorDirectionRepository.save(majorDirection);
    }

    public List<MajorDirectionEntity> getAllMajorDirections() {
        log.info("获取所有专业方向");
        return majorDirectionRepository.findAll();
    }

    public Optional<MajorDirectionEntity> getMajorDirectionById(String id) {
        log.info("根据ID获取专业方向: {}", id);
        return majorDirectionRepository.findById(id);
    }

    public boolean existsById(String id) {
        return majorDirectionRepository.existsById(id);
    }

    public long getMajorDirectionCount() {
        return majorDirectionRepository.count();
    }

    @Transactional
    public MajorDirectionEntity updateMajorDirection(MajorDirectionEntity majorDirection) {
        log.info("更新专业方向: {}", majorDirection.getId());
        validateMajorDirection(majorDirection);
        if (!majorDirectionRepository.existsById(majorDirection.getId())) {
            log.error("专业方向不存在: {}", majorDirection.getId());
            throw new IllegalArgumentException("专业方向不存在: " + majorDirection.getId());
        }
        Optional<MajorDirectionEntity> existingDirection = majorDirectionDao.findByName(majorDirection.getName());
        if (existingDirection.isPresent() && !existingDirection.get().getId().equals(majorDirection.getId())) {
            log.error("专业方向名称已被其他方向使用: {}", majorDirection.getName());
            throw new IllegalArgumentException("专业方向名称已被其他方向使用: " + majorDirection.getName());
        }
        return majorDirectionRepository.save(majorDirection);
    }

    @Transactional
    public void deleteMajorDirection(String id) {
        log.info("删除专业方向: {}", id);
        if (!majorDirectionRepository.existsById(id)) {
            log.error("专业方向不存在: {}", id);
            throw new IllegalArgumentException("专业方向不存在: " + id);
        }
        majorDirectionRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllMajorDirections() {
        log.info("删除所有专业方向");
        majorDirectionRepository.deleteAll();
    }

    public List<MajorDirectionEntity> getMajorDirectionsByGrade(String grade) {
        log.info("根据年级查询专业方向: {}", grade);
        return majorDirectionDao.findByGrade(grade);
    }

    public List<MajorDirectionEntity> getMajorDirectionsByDepartment(String department) {
        log.info("根据院系查询专业方向: {}", department);
        return majorDirectionDao.findByDepartment(department);
    }

    public List<MajorDirectionEntity> getMajorDirectionsByMajorId(String majorId) {
        log.info("根据专业ID查询专业方向: {}", majorId);
        return majorDirectionDao.findByMajorId(majorId);
    }

    public List<MajorDirectionEntity> getMajorDirectionsByMajorName(String majorName) {
        log.info("根据专业名称查询专业方向: {}", majorName);
        return majorDirectionDao.findByMajorName(majorName);
    }

    public List<MajorDirectionEntity> searchMajorDirections(String keyword) {
        log.info("搜索专业方向，关键词: {}", keyword);
        return majorDirectionDao.searchDirections(keyword);
    }

    private void validateMajorDirection(MajorDirectionEntity majorDirection) {
        if (majorDirection == null) {
            throw new IllegalArgumentException("专业方向信息不能为空");
        }
        if (majorDirection.getId() == null || majorDirection.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("专业方向ID不能为空");
        }
        if (majorDirection.getId().length() > 255) {
            throw new IllegalArgumentException("专业方向ID长度不能超过255个字符");
        }
        if (majorDirection.getName() != null && majorDirection.getName().length() > 255) {
            throw new IllegalArgumentException("专业方向名称长度不能超过255个字符");
        }
        if (majorDirection.getGrade() != null && majorDirection.getGrade().length() > 255) {
            throw new IllegalArgumentException("年级长度不能超过255个字符");
        }
        if (majorDirection.getDepartment() != null && majorDirection.getDepartment().length() > 255) {
            throw new IllegalArgumentException("所属院系长度不能超过255个字符");
        }
        if (majorDirection.getMajorId() != null && majorDirection.getMajorId().length() > 255) {
            throw new IllegalArgumentException("所属专业编号长度不能超过255个字符");
        }
        if (majorDirection.getMajorName() != null && majorDirection.getMajorName().length() > 255) {
            throw new IllegalArgumentException("所属专业名称长度不能超过255个字符");
        }
    }
}
