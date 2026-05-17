package com.myshare.controller;

import com.myshare.dto.CommentRequest;
import com.myshare.dto.CommentResponse;
import com.myshare.dto.PagedResponse;
import com.myshare.dto.VoteRequest;
import com.myshare.entity.enums.VoteType;
import com.myshare.service.CommentService;
import com.myshare.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resources/{resourceId}")
public class InteractionController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private VoteService voteService;

    // 评论相关
    @PostMapping("/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long resourceId,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(commentService.addComment(resourceId, request));
    }

    @GetMapping("/comments")
    public ResponseEntity<PagedResponse<CommentResponse>> getComments(
            @PathVariable Long resourceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(commentService.getComments(resourceId, page, size));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long resourceId,
            @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok().build();
    }

    // 投票相关
    @PostMapping("/vote")
    public ResponseEntity<Void> vote(
            @PathVariable Long resourceId,
            @Valid @RequestBody VoteRequest request) {
        voteService.vote(resourceId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/vote")
    public ResponseEntity<VoteType> getUserVote(@PathVariable Long resourceId) {
        return ResponseEntity.ok(voteService.getUserVote(resourceId));
    }
}