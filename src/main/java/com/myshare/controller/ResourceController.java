package com.myshare.controller;

import com.myshare.dto.PagedResponse;
import com.myshare.dto.ResourceDetailResponse;
import com.myshare.dto.ResourceResponse;
import com.myshare.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @GetMapping
    public ResponseEntity<PagedResponse<ResourceResponse>> getResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "latest") String sort) {
        return ResponseEntity.ok(resourceService.getResources(page, size, categoryId, sort));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<ResourceResponse>> searchResources(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(resourceService.searchResources(keyword, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResourceDetailResponse> getResourceDetail(@PathVariable Long id) {
        return ResponseEntity.ok(resourceService.getResourceDetail(id));
    }
}