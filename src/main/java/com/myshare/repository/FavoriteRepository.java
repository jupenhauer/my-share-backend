package com.myshare.repository;

import com.myshare.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserIdAndResourceId(Long userId, Long resourceId);
    Page<Favorite> findByUserIdOrderByResourceCreatedAtDesc(Long userId, Pageable pageable);
    boolean existsByUserIdAndResourceId(Long userId, Long resourceId);
}
