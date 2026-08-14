package com.merchant.api.repository;

import com.merchant.api.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** 查找所有启用的类型 */
    List<Category> findByStatus(Integer status);

    /** 查找启用的父类型 */
    List<Category> findByParentIdAndStatus(Long parentId, Integer status);

    Optional<Category> findByIdAndStatus(Long id, Integer status);
}
