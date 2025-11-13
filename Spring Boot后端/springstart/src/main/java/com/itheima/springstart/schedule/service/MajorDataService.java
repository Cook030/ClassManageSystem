package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.MajorDataDao;
import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.repository.MajorDataRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class MajorDataService {

    private final MajorDataRepository majorDataRepository;
    private final MajorDataDao majorDataDao;

    @Autowired
    public MajorDataService(MajorDataRepository majorDataRepository, MajorDataDao majorDataDao) {
        this.majorDataRepository = majorDataRepository;
        this.majorDataDao = majorDataDao;
    }

    @Transactional
    public MajorDataEntity addMajor(MajorDataEntity major) {
        validateMajor(major);
        if (majorDataRepository.existsById(major.getMajorId())) {
            log.error("专业编号已存在: {}", major.getMajorId());
            throw new IllegalArgumentException("专业编号已存在: " + major.getMajorId());
        }
        
        Optional<MajorDataEntity> existingMajor = getMajorByName(major.getName());
        if (existingMajor.isPresent()) {
            log.error("专业名称已存在: {}", major.getName());
            throw new IllegalArgumentException("专业名称已存在: " + major.getName());
        }
        
        log.info("添加新专业: {}", major.getName());
        return majorDataRepository.save(major);
    }

    public List<MajorDataEntity> getAllMajors() {
        log.info("获取所有专业信息");
        return majorDataRepository.findAll();
    }

    public Optional<MajorDataEntity> getMajorById(String id) {
        log.info("根据ID获取专业信息: {}", id);
        return majorDataRepository.findById(id);
    }

    public boolean existsById(String id) {
        return majorDataRepository.existsById(id);
    }

    public long getMajorCount() {
        return majorDataRepository.count();
    }

    @Transactional
    public MajorDataEntity updateMajor(MajorDataEntity major) {
        validateMajor(major);
        if (!majorDataRepository.existsById(major.getMajorId())) {
            log.error("专业不存在: {}", major.getMajorId());
            throw new IllegalArgumentException("专业不存在: " + major.getMajorId());
        }

        // 检查更新后的名称是否与其他专业冲突
        Optional<MajorDataEntity> existingMajor = getMajorByName(major.getName());
        if (existingMajor.isPresent() && !existingMajor.get().getMajorId().equals(major.getMajorId())) {
            log.error("专业名称已被其他专业使用: {}", major.getName());
            throw new IllegalArgumentException("专业名称已被其他专业使用: " + major.getName());
        }

        log.info("更新专业信息: {}", major.getMajorId());
        return majorDataRepository.save(major);
    }

    @Transactional
    public void deleteMajor(String id) {
        if (!majorDataRepository.existsById(id)) {
            log.error("专业不存在: {}", id);
            throw new IllegalArgumentException("专业不存在: " + id);
        }
        log.info("删除专业: {}", id);
        majorDataRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllMajors() {
        log.info("删除所有专业");
        majorDataRepository.deleteAll();
    }

    public Optional<MajorDataEntity> getMajorByName(String name) {
        log.info("通过名称查询专业: {}", name);
        return majorDataDao.findMajorByName(name);
    }

    public List<MajorDataEntity> getMajorsByDepartment(String department) {
        log.info("查询院系下的所有专业: {}", department);
        return majorDataDao.findMajorsByDepartment(department);
    }

    public List<MajorDataEntity> getMajorsByStudyDuration(Integer duration) {
        log.info("查询学制为 {} 年的专业", duration);
        return majorDataDao.findMajorsByStudyDuration(duration);
    }

    public List<MajorDataEntity> getMajorsByEducationLevel(String level) {
        log.info("查询学历层次为 {} 的专业", level);
        return majorDataDao.findMajorsByEducationLevel(level);
    }

    public List<MajorDataEntity> getMajorsByEstablishmentStatus(String status) {
        log.info("查询设立状态为 {} 的专业", status);
        return majorDataDao.findMajorsByEstablishmentStatus(status);
    }

    public List<MajorDataEntity> searchMajors(String keyword) {
        log.info("搜索专业，关键词: {}", keyword);
        return majorDataDao.searchMajors(keyword);
    }

    private void validateMajor(MajorDataEntity major) {
        if (major == null) {
            throw new IllegalArgumentException("专业信息不能为空");
        }
        if (major.getMajorId() == null || major.getMajorId().trim().isEmpty()) {
            throw new IllegalArgumentException("专业编号不能为空");
        }
        if (major.getMajorId().length() > 255) {
            throw new IllegalArgumentException("专业编号长度不能超过255个字符");
        }
        if (major.getName() != null && major.getName().length() > 255) {
            throw new IllegalArgumentException("专业名称长度不能超过255个字符");
        }
        if (major.getEnglishName() != null && major.getEnglishName().length() > 255) {
            throw new IllegalArgumentException("专业英文名称长度不能超过255个字符");
        }
        if (major.getStudyDuration() == null) {
            throw new IllegalArgumentException("学制不能为空");
        }
        if (major.getStudyDuration() < 0) {
            throw new IllegalArgumentException("学制不能为负数");
        }
        if (major.getStudyDuration() > 10) {
            throw new IllegalArgumentException("学制不能超过10年");
        }
        if (major.getEstablishmentStatus() != null && major.getEstablishmentStatus().length() > 255) {
            throw new IllegalArgumentException("专业设立状态长度不能超过255个字符");
        }
        if (major.getAffiliatedDepartment() != null && major.getAffiliatedDepartment().length() > 255) {
            throw new IllegalArgumentException("所属院系长度不能超过255个字符");
        }
        if (major.getEducationLevel() != null && major.getEducationLevel().length() > 255) {
            throw new IllegalArgumentException("学历层次长度不能超过255个字符");
        }
    }
}
