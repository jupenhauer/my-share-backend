package com.myshare.service;

import com.myshare.dto.CategoryRequest;
import com.myshare.dto.CategoryResponse;
import com.myshare.entity.Category;
import com.myshare.repository.CategoryRepository;
import com.myshare.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    public void deleteCategory(Long id) {
        long count = resourceRepository.countByCategoryId(id);
        if (count > 0) {
            throw new RuntimeException("该分类下还有资源，无法删除");
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setIcon(category.getIcon());
        response.setSortOrder(category.getSortOrder());
        response.setResourceCount(resourceRepository.countByCategoryId(category.getId()));
        return response;
    }
}
