package com.myshare.repository;

import com.myshare.entity.Resource;
import com.myshare.entity.enums.ResourceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    Page<Resource> findByStatus(ResourceStatus status, Pageable pageable);
    Page<Resource> findByStatusAndCategoryId(ResourceStatus status, Long categoryId, Pageable pageable);

    @Query("SELECT r FROM Resource r WHERE r.status = :status AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Resource> searchByKeyword(@Param("status") ResourceStatus status, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(r) FROM Resource r WHERE r.category.id = :categoryId")
    long countByCategoryId(@Param("categoryId") Long categoryId);
}
