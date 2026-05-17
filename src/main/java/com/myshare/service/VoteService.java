package com.myshare.service;

import com.myshare.dto.VoteRequest;
import com.myshare.entity.Resource;
import com.myshare.entity.User;
import com.myshare.entity.Vote;
import com.myshare.entity.enums.VoteType;
import com.myshare.repository.ResourceRepository;
import com.myshare.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VoteService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private AuthService authService;

    @Transactional
    public void vote(Long resourceId, VoteRequest request) {
        User user = authService.getCurrentUser();
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("资源不存在"));

        Vote existingVote = voteRepository.findByUserIdAndResourceId(user.getId(), resourceId)
                .orElse(null);

        if (existingVote != null) {
            if (existingVote.getType() == request.getVoteType()) {
                // 取消投票
                updateResourceVoteCount(resource, existingVote.getType(), -1);
                voteRepository.delete(existingVote);
            } else {
                // 改变投票类型
                updateResourceVoteCount(resource, existingVote.getType(), -1);
                updateResourceVoteCount(resource, request.getVoteType(), 1);
                existingVote.setType(request.getVoteType());
                voteRepository.save(existingVote);
            }
        } else {
            // 新投票
            Vote vote = new Vote();
            vote.setUser(user);
            vote.setResource(resource);
            vote.setType(request.getVoteType());
            voteRepository.save(vote);
            updateResourceVoteCount(resource, request.getVoteType(), 1);
        }

        resourceRepository.save(resource);
    }

    private void updateResourceVoteCount(Resource resource, VoteType type, int delta) {
        if (type == VoteType.LIKE) {
            resource.setLikeCount(resource.getLikeCount() + delta);
        } else {
            resource.setDislikeCount(resource.getDislikeCount() + delta);
        }
    }

    public VoteType getUserVote(Long resourceId) {
        User user = authService.getCurrentUser();
        return voteRepository.findByUserIdAndResourceId(user.getId(), resourceId)
                .map(Vote::getType)
                .orElse(null);
    }
}