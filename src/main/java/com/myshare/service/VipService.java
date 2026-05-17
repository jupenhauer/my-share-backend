package com.myshare.service;

import com.myshare.dto.VipPlanResponse;
import com.myshare.dto.VipStatusResponse;
import com.myshare.entity.User;
import com.myshare.entity.VipPlan;
import com.myshare.entity.enums.VipLevel;
import com.myshare.repository.UserRepository;
import com.myshare.repository.VipPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VipService {

    @Autowired
    private VipPlanRepository vipPlanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    public List<VipPlanResponse> getActivePlans() {
        return vipPlanRepository.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(this::toPlanResponse)
                .collect(Collectors.toList());
    }

    public VipStatusResponse getVipStatus() {
        User user = authService.getCurrentUser();
        return getVipStatus(user);
    }

    public VipStatusResponse getVipStatus(User user) {
        VipStatusResponse response = new VipStatusResponse();
        response.setVipLevel(user.getVipLevel().name());
        response.setVipExpireTime(user.getVipExpireTime());

        boolean isVip = user.getVipLevel() == VipLevel.VIP &&
                (user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now()));

        response.setVip(isVip);

        if (isVip && user.getVipExpireTime() != null) {
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), user.getVipExpireTime());
            response.setDaysRemaining(Math.max(0, days));
        } else {
            response.setDaysRemaining(0L);
        }

        return response;
    }

    @Transactional
    public VipStatusResponse subscribeVip(Long planId) {
        User user = authService.getCurrentUser();
        VipPlan plan = vipPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("VIP套餐不存在"));

        if (!plan.getActive()) {
            throw new RuntimeException("该套餐已下架");
        }

        // 计算VIP到期时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime;

        if (user.getVipLevel() == VipLevel.VIP && user.getVipExpireTime() != null && user.getVipExpireTime().isAfter(now)) {
            // 如果已经是VIP且未过期，在原有基础上延长
            expireTime = user.getVipExpireTime().plusDays(plan.getDurationDays());
        } else {
            // 新开通或已过期，从现在开始计算
            expireTime = now.plusDays(plan.getDurationDays());
        }

        user.setVipLevel(VipLevel.VIP);
        user.setVipExpireTime(expireTime);
        userRepository.save(user);

        return getVipStatus(user);
    }

    @Transactional
    public void cancelVip() {
        User user = authService.getCurrentUser();
        user.setVipLevel(VipLevel.NORMAL);
        user.setVipExpireTime(null);
        userRepository.save(user);
    }

    private VipPlanResponse toPlanResponse(VipPlan plan) {
        VipPlanResponse response = new VipPlanResponse();
        response.setId(plan.getId());
        response.setName(plan.getName());
        response.setDescription(plan.getDescription());
        response.setDurationDays(plan.getDurationDays());
        response.setPrice(plan.getPrice());
        response.setSortOrder(plan.getSortOrder());
        return response;
    }
}