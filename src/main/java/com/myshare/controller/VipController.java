package com.myshare.controller;

import com.myshare.dto.VipPlanResponse;
import com.myshare.dto.VipStatusResponse;
import com.myshare.service.VipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vip")
public class VipController {

    @Autowired
    private VipService vipService;

    @GetMapping("/plans")
    public ResponseEntity<List<VipPlanResponse>> getPlans() {
        return ResponseEntity.ok(vipService.getActivePlans());
    }

    @GetMapping("/status")
    public ResponseEntity<VipStatusResponse> getVipStatus() {
        return ResponseEntity.ok(vipService.getVipStatus());
    }

    @PostMapping("/subscribe/{planId}")
    public ResponseEntity<VipStatusResponse> subscribeVip(@PathVariable Long planId) {
        return ResponseEntity.ok(vipService.subscribeVip(planId));
    }

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelVip() {
        vipService.cancelVip();
        return ResponseEntity.ok().build();
    }
}