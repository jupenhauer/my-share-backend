package com.myshare.repository;

import com.myshare.entity.VipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VipPlanRepository extends JpaRepository<VipPlan, Long> {
    List<VipPlan> findByActiveTrueOrderBySortOrderAsc();
}