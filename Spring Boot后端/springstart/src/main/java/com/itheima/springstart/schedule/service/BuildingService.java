package com.itheima.springstart.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.BuildingDao;
import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.repository.BuildingRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final BuildingDao buildingDao;

    @Autowired
    public BuildingService(BuildingRepository buildingRepository, BuildingDao buildingDao) {
        this.buildingRepository = buildingRepository;
        this.buildingDao = buildingDao;
    }

    // 添加教学楼
    @Transactional
    public Building addBuilding(Building building) {
        // 检查ID是否已存在
        if (buildingRepository.existsById(building.getId())) {
            throw new IllegalArgumentException("教学楼编号已存在：" + building.getId());
        }
        // 检查名称是否已存在
        if (getBuildingByName(building.getName()).isPresent()) {
            throw new IllegalArgumentException("教学楼名称已存在：" + building.getName());
        }
        log.info("新增教学楼: {}", building);
        return buildingRepository.save(building);
    }

    // 获取所有教学楼
    public List<Building> getAllBuildings() {
        return buildingRepository.findAll();
    }

    // 根据ID获取教学楼
    public Optional<Building> getBuildingById(String id) {
        return buildingRepository.findById(id);
    }

    // 检查教学楼是否存在
    public boolean existsById(String id) {
        return buildingRepository.existsById(id);
    }

    // 获取教学楼总数
    public long getBuildingCount() {
        return buildingRepository.count();
    }

    // 更新教学楼信息
    @Transactional
    public Building updateBuilding(Building building) {
        if (!buildingRepository.existsById(building.getId())) {
            throw new IllegalArgumentException("教学楼不存在：" + building.getId());
        }
        // 检查更新后的名称是否与其他教学楼冲突
        Optional<Building> existingBuilding = getBuildingByName(building.getName());
        if (existingBuilding.isPresent() && !existingBuilding.get().getId().equals(building.getId())) {
            throw new IllegalArgumentException("教学楼名称已被其他教学楼使用：" + building.getName());
        }
        log.info("更新教学楼: {}", building);
        return buildingRepository.save(building);
    }

    // 删除教学楼
    @Transactional
    public void deleteBuilding(String id) {
        if (!buildingRepository.existsById(id)) {
            throw new IllegalArgumentException("教学楼不存在：" + id);
        }
        log.info("删除教学楼: {}", id);
        buildingRepository.deleteById(id);
    }

    // 删除所有教学楼
    @Transactional
    public void deleteAllBuildings() {
        log.warn("删除所有教学楼");
        buildingRepository.deleteAll();
    }

    // 获取指定校区的所有教学楼
    public List<Building> getBuildingsByCampus(String campus) {
        return buildingDao.findBuildingsByCampus(campus);
    }

    // 通过教学楼名称查询信息
    public Optional<Building> getBuildingByName(String name) {
        return buildingDao.findBuildingByName(name);
    }

    // 获取所有可用的教学楼
    public List<Building> getAvailableBuildings() {
        return buildingDao.findAvailableBuildings();
    }

    // 根据校区和可用状态查询教学楼
    public List<Building> getBuildingsByCampusAndAvailable(String campus, String available) {
        return buildingDao.findBuildingsByCampusAndAvailable(campus, available);
    }

    // 搜索教学楼
    public List<Building> searchBuildings(String keyword) {
        return buildingDao.searchBuildings(keyword);
    }
}
