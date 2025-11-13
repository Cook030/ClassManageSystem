package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.ClassEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class ClassDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过专业名称查询所有班级信息
    public List<ClassEntity> findClassesByProfessionalName(String professionalName) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.professionalName = :professionalName ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("professionalName", professionalName);
        return query.getResultList();
    }

    // 通过院系名称查询所有班级信息
    public List<ClassEntity> findClassesByAffiliation(String affiliation) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.affiliation = :affiliation ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("affiliation", affiliation);
        return query.getResultList();
    }

    // 通过班级名称查询班级信息
    public Optional<ClassEntity> findClassByName(String name) {
        try {
            String jpql = "SELECT c FROM ClassEntity c WHERE c.name = :name";
            TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
            query.setParameter("name", name);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // 根据入学年份查询班级
    public List<ClassEntity> findClassesByAdmissionYear(Integer admissionYear) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.admissionYear = :admissionYear ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("admissionYear", admissionYear);
        return query.getResultList();
    }

    // 根据校区查询班级
    public List<ClassEntity> findClassesByCampus(String campus) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.campus = :campus ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("campus", campus);
        return query.getResultList();
    }

    // 查询已毕业的班级
    public List<ClassEntity> findGraduatedClasses() {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.graOrNot = 'YES' ORDER BY c.id";
        return entityManager.createQuery(jpql, ClassEntity.class).getResultList();
    }

    // 根据专业编号查询班级
    public List<ClassEntity> findClassesByProfessionalId(String professionalId) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.professionalId = :professionalId ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("professionalId", professionalId);
        return query.getResultList();
    }

    // 模糊搜索班级
    public List<ClassEntity> searchClasses(String keyword) {
        String jpql = "SELECT c FROM ClassEntity c WHERE c.name LIKE :keyword OR c.affiliation LIKE :keyword OR c.professionalName LIKE :keyword ORDER BY c.id";
        TypedQuery<ClassEntity> query = entityManager.createQuery(jpql, ClassEntity.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}
