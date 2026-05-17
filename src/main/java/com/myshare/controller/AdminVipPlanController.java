package com.myshare.controller;

import com.myshare.entity.VipPlan;
import com.myshare.repository.VipPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/vip-plans")
public class AdminVipPlanController {

    @Autowired
    private VipPlanRepository vipPlanRepository;

    @GetMapping
    public ResponseEntity<List<VipPlan>> getAllPlans() {
        return ResponseEntity.ok(vipPlanRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<VipPlan> createPlan(@RequestBody VipPlan plan) {
        return ResponseEntity.ok(vipPlanRepository.save(plan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VipPlan> updatePlan(@PathVariable Long id, @RequestBody VipPlan plan) {
        VipPlan existing = vipPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("套餐不存在"));
        existing.setName(plan.getName());
        existing.setDescription(plan.getDescription());
        existing.setDurationDays(plan.getDurationDays());
        existing.setPrice(plan.getPrice());
        existing.setSortOrder(plan.getSortOrder());
        existing.setActive(plan.getActive());
        return ResponseEntity.ok(vipPlanRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        vipPlanRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}