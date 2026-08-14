package com.merchant.api.repository;

import com.merchant.api.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByName(String name);

    /** 自增 use_count，用于标签去重 */
    @Modifying
    @Query("UPDATE Tag t SET t.useCount = t.useCount + 1 WHERE t.name = :name")
    int incrementUseCount(@Param("name") String name);
}
