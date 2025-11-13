package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.Building;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest

class BuildingDaoTest {

    @PersistenceContext
    private EntityManager entityManager;

    private BuildingDao buildingDao;

    @BeforeEach
    void setUp() {
        buildingDao = new BuildingDao();
        buildingDao.entityManager = entityManager;

        // 添加测试数据
        Building building = new Building("B101", "Science Building", "Main", "Y");
        entityManager.persist(building);
        entityManager.flush();
    }

    /**
     * 测试通过名称查找建筑
     */
    @Test
    void findBuildingByName_ShouldReturnEntity() {
        Optional<Building> found = buildingDao.findBuildingByName("Science Building");

        assertTrue(found.isPresent(), "应当能找到对应建筑");
        assertEquals("B101", found.get().getId(), "建筑 ID 应当匹配");
    }

    /**
     * 测试查找不存在的建筑名称，返回空
     */
    @Test
    void findBuildingByName_ShouldReturnEmpty() {
        Optional<Building> found = buildingDao.findBuildingByName("Unknown Building");

        assertFalse(found.isPresent(), "应当找不到该建筑");
    }

    /**
     * 测试通过校区查找建筑
     */
    @Test
    void findBuildingsByCampus_ShouldReturnList() {
        List<Building> buildings = buildingDao.findBuildingsByCampus("Main");

        assertFalse(buildings.isEmpty(), "应当找到建筑");
        assertEquals(1, buildings.size(), "应当返回 1 个建筑");
    }

    /**
     * 测试查找不存在的校区，返回空列表
     */
    @Test
    void findBuildingsByCampus_ShouldReturnEmptyList() {
        List<Building> buildings = buildingDao.findBuildingsByCampus("Unknown Campus");

        assertTrue(buildings.isEmpty(), "应当找不到任何建筑");
    }
}