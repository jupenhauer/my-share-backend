package com.myshare.controller;

import com.myshare.dto.PagedResponse;
import com.myshare.dto.ResourceRequest;
import com.myshare.dto.ResourceResponse;
import com.myshare.entity.Resource;
import com.myshare.entity.User;
import com.myshare.service.AuthService;
import com.myshare.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/resources")
public class AdminResourceController {

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<PagedResponse<ResourceResponse>> getAllResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(resourceService.getResources(page, size, categoryId, "latest"));
    }

    @PostMapping
    public ResponseEntity<Resource> createResource(@Valid @RequestBody ResourceRequest request) {
        User user = authService.getCurrentUser();
        Resource resource = resourceService.createResource(request, user);
        return ResponseEntity.ok(resource);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Resource> updateResource(@PathVariable Long id, @Valid @RequestBody ResourceRequest request) {
        User user = authService.getCurrentUser();
        Resource resource = resourceService.updateResource(id, request, user);
        return ResponseEntity.ok(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> toggleStatus(@PathVariable Long id) {
        resourceService.toggleResourceStatus(id);
        return ResponseEntity.ok().build();
    }
}