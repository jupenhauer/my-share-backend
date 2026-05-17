package com.myshare.controller;

import com.myshare.dto.PagedResponse;
import com.myshare.dto.ResourceResponse;
import com.myshare.dto.UserResponse;
import com.myshare.dto.UserUpdateRequest;
import com.myshare.entity.Favorite;
import com.myshare.entity.Resource;
import com.myshare.entity.User;
import com.myshare.repository.FavoriteRepository;
import com.myshare.service.AuthService;
import com.myshare.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private AuthService authService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile() {
        User user = authService.getCurrentUser();
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole().name());
        response.setVipLevel(user.getVipLevel());
        response.setVipExpireTime(user.getVipExpireTime());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UserUpdateRequest request) {
        User user = userService.updateCurrentUser(request);
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole().name());
        response.setVipLevel(user.getVipLevel());
        response.setVipExpireTime(user.getVipExpireTime());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/favorites")
    public ResponseEntity<PagedResponse<ResourceResponse>> getFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = authService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        Page<Favorite> favoritePage = favoriteRepository.findByUserIdOrderByResourceCreatedAtDesc(user.getId(), pageable);

        Page<ResourceResponse> responsePage = favoritePage.map(fav -> {
            Resource resource = fav.getResource();
            ResourceResponse response = new ResourceResponse();
            response.setId(resource.getId());
            response.setTitle(resource.getTitle());
            response.setDescription(resource.getDescription());
            response.setCategoryName(resource.getCategory().getName());
            response.setCategoryId(resource.getCategory().getId());
            response.setCoverImage(resource.getCoverImage());
            response.setLinkVisibility(resource.getLinkVisibility());
            response.setLikeCount(resource.getLikeCount());
            response.setDislikeCount(resource.getDislikeCount());
            response.setViewCount(resource.getViewCount());
            response.setFavoriteCount(resource.getFavoriteCount());
            response.setCreatedAt(resource.getCreatedAt());
            return response;
        });

        return ResponseEntity.ok(PagedResponse.of(responsePage));
    }
}