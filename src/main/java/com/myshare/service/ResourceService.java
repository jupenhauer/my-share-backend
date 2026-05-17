package com.myshare.service;

import com.myshare.dto.PagedResponse;
import com.myshare.dto.ResourceDetailResponse;
import com.myshare.dto.ResourceRequest;
import com.myshare.dto.ResourceResponse;
import com.myshare.entity.Category;
import com.myshare.entity.Resource;
import com.myshare.entity.User;
import com.myshare.entity.enums.LinkVisibility;
import com.myshare.entity.enums.ResourceStatus;
import com.myshare.entity.enums.VipLevel;
import com.myshare.repository.CategoryRepository;
import com.myshare.repository.FavoriteRepository;
import com.myshare.repository.ResourceRepository;
import com.myshare.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private AuthService authService;

    public PagedResponse<ResourceResponse> getResources(int page, int size, Long categoryId, String sort) {
        Sort sorting = getSort(sort);
        Pageable pageable = PageRequest.of(page, size, sorting);

        Page<Resource> resourcePage;
        if (categoryId != null) {
            resourcePage = resourceRepository.findByStatusAndCategoryId(ResourceStatus.PUBLISHED, categoryId, pageable);
        } else {
            resourcePage = resourceRepository.findByStatus(ResourceStatus.PUBLISHED, pageable);
        }

        Page<ResourceResponse> responsePage = resourcePage.map(this::toResponse);
        return PagedResponse.of(responsePage);
    }

    public PagedResponse<ResourceResponse> searchResources(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Resource> resourcePage = resourceRepository.searchByKeyword(ResourceStatus.PUBLISHED, keyword, pageable);
        Page<ResourceResponse> responsePage = resourcePage.map(this::toResponse);
        return PagedResponse.of(responsePage);
    }

    public ResourceDetailResponse getResourceDetail(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("资源不存在"));

        if (resource.getStatus() != ResourceStatus.PUBLISHED) {
            throw new RuntimeException("资源未发布");
        }

        // 增加浏览数
        resource.setViewCount(resource.getViewCount() + 1);
        resourceRepository.save(resource);

        ResourceDetailResponse response = toDetailResponse(resource);

        // 检查链接可见性
        User currentUser = getCurrentUserOrNull();
        boolean linkVisible = checkLinkVisibility(resource, currentUser);
        response.setLinkVisible(linkVisible);

        // 只有可见时才返回链接信息
        if (linkVisible) {
            response.setLink(resource.getLink());
            response.setLinkCode(resource.getLinkCode());
        }

        if (currentUser != null) {
            response.setIsFavorited(favoriteRepository.existsByUserIdAndResourceId(currentUser.getId(), id));
            voteRepository.findByUserIdAndResourceId(currentUser.getId(), id)
                    .ifPresent(vote -> response.setUserVoteType(vote.getType().name()));
        }

        return response;
    }

    public Resource createResource(ResourceRequest request, User user) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        Resource resource = new Resource();
        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription());
        resource.setCategory(category);
        resource.setCoverImage(request.getCoverImage());
        resource.setLink(request.getLink());
        resource.setLinkCode(request.getLinkCode());
        resource.setLinkVisibility(request.getLinkVisibility());
        resource.setUser(user);
        resource.setStatus(ResourceStatus.PUBLISHED);

        return resourceRepository.save(resource);
    }

    public Resource updateResource(Long id, ResourceRequest request, User user) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("资源不存在"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription());
        resource.setCategory(category);
        resource.setCoverImage(request.getCoverImage());
        resource.setLink(request.getLink());
        resource.setLinkCode(request.getLinkCode());
        resource.setLinkVisibility(request.getLinkVisibility());

        return resourceRepository.save(resource);
    }

    public void deleteResource(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("资源不存在"));
        resourceRepository.delete(resource);
    }

    public void toggleResourceStatus(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("资源不存在"));
        if (resource.getStatus() == ResourceStatus.PUBLISHED) {
            resource.setStatus(ResourceStatus.UNPUBLISHED);
        } else {
            resource.setStatus(ResourceStatus.PUBLISHED);
        }
        resourceRepository.save(resource);
    }

    private Sort getSort(String sort) {
        if ("hot".equals(sort)) {
            return Sort.by(Sort.Direction.DESC, "viewCount");
        } else if ("favorites".equals(sort)) {
            return Sort.by(Sort.Direction.DESC, "favoriteCount");
        } else if ("downloads".equals(sort)) {
            return Sort.by(Sort.Direction.DESC, "downloadCount");
        }
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }

    private boolean checkLinkVisibility(Resource resource, User user) {
        if (user == null) {
            return false;
        }
        if (resource.getLinkVisibility() == LinkVisibility.LOGIN) {
            return true;
        }
        if (resource.getLinkVisibility() == LinkVisibility.VIP) {
            return user.getVipLevel() == VipLevel.VIP &&
                    (user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now()));
        }
        return false;
    }

    private User getCurrentUserOrNull() {
        try {
            return authService.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    private ResourceResponse toResponse(Resource resource) {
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
    }

    private ResourceDetailResponse toDetailResponse(Resource resource) {
        ResourceDetailResponse response = new ResourceDetailResponse();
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
        response.setDownloadCount(resource.getDownloadCount());
        response.setFavoriteCount(resource.getFavoriteCount());
        response.setStatus(resource.getStatus());
        response.setCreatedAt(resource.getCreatedAt());
        response.setUpdatedAt(resource.getUpdatedAt());
        response.setIsFavorited(false);
        response.setUserVoteType(null);
        return response;
    }
}