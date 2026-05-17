package com.myshare.service;

import com.myshare.dto.CommentRequest;
import com.myshare.dto.CommentResponse;
import com.myshare.dto.PagedResponse;
import com.myshare.entity.Comment;
import com.myshare.entity.Resource;
import com.myshare.entity.User;
import com.myshare.repository.CommentRepository;
import com.myshare.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private AuthService authService;

    @Transactional
    public CommentResponse addComment(Long resourceId, CommentRequest request) {
        User user = authService.getCurrentUser();
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("资源不存在"));

        Comment comment = new Comment();
        comment.setResource(resource);
        comment.setUser(user);
        comment.setContent(request.getContent());

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    public PagedResponse<CommentResponse> getComments(Long resourceId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> commentPage = commentRepository.findByResourceIdOrderByCreatedAtDesc(resourceId, pageable);

        Page<CommentResponse> responsePage = commentPage.map(this::toResponse);
        return PagedResponse.of(responsePage);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        User user = authService.getCurrentUser();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权删除此评论");
        }

        commentRepository.delete(comment);
    }

    private CommentResponse toResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setUsername(comment.getUser().getUsername());
        response.setUserAvatar(comment.getUser().getAvatar());
        response.setContent(comment.getContent());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }
}